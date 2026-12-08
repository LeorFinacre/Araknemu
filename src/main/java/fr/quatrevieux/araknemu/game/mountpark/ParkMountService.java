/*
 * This file is part of Araknemu.
 *
 * Araknemu is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Araknemu is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with Araknemu.  If not, see <https://www.gnu.org/licenses/>.
 *
 * Copyright (c) 2017-2026 Leor Finacre
 */

package fr.quatrevieux.araknemu.game.mountpark;

import fr.arakne.utils.maps.constant.Direction;
import fr.arakne.utils.maps.path.Decoder;
import fr.arakne.utils.maps.path.Path;
import fr.arakne.utils.maps.path.PathStep;
import fr.arakne.utils.value.helper.RandomUtil;
import fr.quatrevieux.araknemu.game.mount.MountBreedingService;
import fr.quatrevieux.araknemu.network.game.out.game.ObjectExternalFrame;
import fr.quatrevieux.araknemu.network.game.out.mountpark.ParkMountEmote;
import fr.quatrevieux.araknemu.util.ExecutorFactory;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import fr.quatrevieux.araknemu.data.living.entity.mountpark.MountParkItem;
import fr.quatrevieux.araknemu.game.PreloadableService;
import fr.quatrevieux.araknemu.game.event.GameStopped;
import fr.quatrevieux.araknemu.game.exploration.map.cell.ExplorationMapCell;
import fr.quatrevieux.araknemu.game.exploration.map.event.CreatureMoving;
import fr.quatrevieux.araknemu.game.listener.map.mountpark.MoveParkMountOnEmote;
import org.apache.logging.log4j.Logger;
import fr.quatrevieux.araknemu.core.event.EventsSubscriber;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.data.living.entity.mount.Mount;
import fr.quatrevieux.araknemu.data.living.entity.player.Player;
import fr.quatrevieux.araknemu.data.living.repository.mount.MountRepository;
import fr.quatrevieux.araknemu.data.living.repository.player.PlayerRepository;
import fr.quatrevieux.araknemu.data.world.entity.environment.MountPark;
import fr.quatrevieux.araknemu.data.world.repository.environment.MountParkRepository;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.event.MapLoaded;
import fr.quatrevieux.araknemu.game.exploration.mountpark.GameMountPark;
import fr.quatrevieux.araknemu.game.mount.GameMount;
import fr.quatrevieux.araknemu.game.mount.MountService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import org.checkerframework.checker.index.qual.IndexFor;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Handle the mounts stored into the mount parks
 */
public final class ParkMountService implements EventsSubscriber, PreloadableService {
    /**
     * The move distance of the random moves
     */
    public static final int RANDOM_MOVE_DISTANCE = 3;

    /**
     * Interval in seconds between two random move checks
     */
    public static final int RANDOM_MOVE_INTERVAL = 5;

    /**
     * Chance, in percent, for a mount to move at each check : one move every 15 to 20 seconds on average
     */
    public static final int RANDOM_MOVE_CHANCE = 30;

    /**
     * The frame of the breeding item played when a mount touches it
     */
    public static final int ITEM_ANIMATION_FRAME = 2;

    /**
     * Delay in milliseconds before playing the reproduction animation : the time for the mount to arrive
     */
    public static final int ITEM_ANIMATION_DELAY = 1500;

    /**
     * Margin in milliseconds added to the move duration before playing the item animation
     */
    public static final int ITEM_ANIMATION_MARGIN = 200;

    /**
     * The emote animation played by the mounts during the reproduction
     */
    public static final int REPRODUCTION_EMOTE = 4;

    /**
     * The rest emote animation, played by a tired mount in front of an item
     */
    public static final int REST_EMOTE = 19;

    private final MountService mountService;
    private final MountRepository repository;
    private final PlayerRepository playerRepository;
    private final MountParkRepository parkRepository;
    private final ParkItemService itemService;
    private final MountBreedingService breedingService;
    private final GameConfiguration configuration;
    private final RandomUtil random = new RandomUtil();
    private final ScheduledExecutorService executor = ExecutorFactory.createSingleThread();

    private final Map<Integer, ParkMount> mounts = new ConcurrentHashMap<>();
    private @MonotonicNonNull Map<Integer, List<Mount>> stored;

    public ParkMountService(MountService mountService, MountRepository repository, PlayerRepository playerRepository, MountParkRepository parkRepository, ParkItemService itemService, MountBreedingService breedingService, GameConfiguration configuration) {
        this.breedingService = breedingService;
        this.itemService = itemService;
        this.mountService = mountService;
        this.repository = repository;
        this.playerRepository = playerRepository;
        this.parkRepository = parkRepository;
        this.configuration = configuration;
    }

    @Override
    public void preload(Logger logger) {
        executor.scheduleAtFixedRate(() -> moveRandomly(logger), RANDOM_MOVE_INTERVAL, RANDOM_MOVE_INTERVAL, TimeUnit.SECONDS);
    }

    @Override
    public String name() {
        return "mountpark.mounts";
    }

    @Override
    public Listener[] listeners() {
        return new Listener[] {
            new Listener<MapLoaded>() {
                @Override
                public void on(MapLoaded event) {
                    event.map().dispatcher().add(new MoveParkMountOnEmote(ParkMountService.this));
                    load(event.map());
                }

                @Override
                public Class<MapLoaded> event() {
                    return MapLoaded.class;
                }
            },
            new Listener<GameStopped>() {
                @Override
                public void on(GameStopped event) {
                    executor.shutdownNow();
                    saveAll();
                }

                @Override
                public Class<GameStopped> event() {
                    return GameStopped.class;
                }
            },
        };
    }

    /**
     * Get the mounts displayed on the park map
     */
    public Collection<ParkMount> byMap(int mapId) {
        return mounts.values().stream()
            .filter(mount -> mount.map().id() == mapId)
            .collect(Collectors.toList())
        ;
    }

    /**
     * Get all the mounts stored into the park, including those of a park map which is not loaded yet
     *
     * @param mapId The park map id
     */
    public List<ParkMountSummary> summaries(int mapId) {
        final List<ParkMountSummary> summaries = new ArrayList<>();

        for (ParkMount mount : byMap(mapId)) {
            summaries.add(new ParkMountSummary(mount.mount().entity().modelId(), mount.mount().name(), mount.mount().entity().ownerId(), mount.ownerName()));
        }

        for (Mount entity : stored().getOrDefault(mapId, Collections.emptyList())) {
            summaries.add(new ParkMountSummary(entity.modelId(), entity.name(), entity.ownerId(), ownerName(entity.ownerId())));
        }

        return summaries;
    }

    /**
     * Get the mounts of the player stored into the park
     */
    public Collection<GameMount> byOwner(GamePlayer owner, int mapId) {
        return byMap(mapId).stream()
            .map(ParkMount::mount)
            .filter(mount -> mount.entity().ownerId() == owner.id())
            .collect(Collectors.toList())
        ;
    }

    /**
     * Get a mount of the player stored into the park
     *
     * @return The mount, or null if the mount is not found in this park, or not owned by the player
     */
    public @Nullable GameMount get(GamePlayer owner, int mapId, int mountId) {
        final ParkMount parkMount = mounts.get(mountId);

        if (parkMount == null || parkMount.map().id() != mapId || parkMount.mount().entity().ownerId() != owner.id()) {
            return null;
        }

        return parkMount.mount();
    }

    /**
     * Check if the park can store one more mount
     */
    public boolean isFull(GameMountPark park) {
        return byMap(park.mapId()).size() >= park.mountCapacity();
    }

    /**
     * Put a mount into the park
     * The mount is displayed on the park map
     *
     * @param map The park map
     * @param park The park
     * @param mount The mount to store
     * @param owner The mount owner
     */
    public void put(ExplorationMap map, GameMountPark park, GameMount mount, GamePlayer owner) {
        mount.entity().setLocation(Mount.LOCATION_PARK);
        mount.entity().setParkMapId(map.id());
        mount.entity().setRiding(false);
        mount.entity().setParkCell(-1);
        mountService.save(mount);

        display(map, park.mountCell(), park.cells(), mount, owner.name());
    }

    /**
     * Remove the mount from the park, and store it into the shed
     *
     * @return The mount, or null if the mount is not in the park
     */
    public @Nullable GameMount take(int mountId) {
        final ParkMount parkMount = mounts.remove(mountId);

        if (parkMount == null) {
            return null;
        }

        parkMount.map().remove(parkMount);

        final GameMount mount = parkMount.mount();

        mount.entity().setLocation(Mount.LOCATION_SHED);
        mount.entity().setParkMapId(0);
        mount.entity().setParkCell(-1);
        mountService.save(mount);

        return mount;
    }

    /**
     * Move randomly all the stored mounts, in a diagonal direction
     */
    public void moveAll() {
        for (ParkMount mount : mounts.values()) {
            moveRandomly(mount);
        }
    }

    /**
     * Move a mount in a random diagonal direction, of 1 to 3 cells
     */
    public void moveRandomly(ParkMount mount) {
        move(mount, random.of(Arrays.asList(Direction.restrictedDirections())), random.rand(1, RANDOM_MOVE_DISTANCE), true);
    }

    /**
     * Periodic random moves : each mount has a chance to move, so the mounts do not move all together
     */
    private void moveRandomly(Logger logger) {
        try {
            for (ParkMount mount : mounts.values()) {
                if (random.bool(RANDOM_MOVE_CHANCE)) {
                    moveRandomly(mount);
                }
            }
        } catch (RuntimeException e) {
            // Keep the periodic task alive
            logger.error("Failed to move the park mounts", e);
        }
    }

    /**
     * Move a mount into the park, in a straight line
     * The mount stops at the limit of the park, or when it touches a breeding item.
     * A tired mount (240 points) cannot touch the items anymore.
     *
     * @param mount The mount to move
     * @param direction The direction
     * @param distance The maximum number of cells
     * @param forward true to move in the given direction, false to move in the opposite direction
     */
    public void move(ParkMount mount, Direction direction, int distance, boolean forward) {
        final Direction moveDirection = forward ? direction : direction.opposite();
        final ExplorationMap map = mount.map();
        final Decoder<ExplorationMapCell> decoder = new Decoder<>(map);
        final Path<ExplorationMapCell> path = new Path<>(decoder);

        ExplorationMapCell current = mount.cell();
        MountParkItem blocking = null;

        // The start step must have a different direction than the next steps :
        // the encoder compresses the steps with the same direction, and the start cell would be lost
        path.add(new PathStep<>(current, moveDirection.opposite()));

        for (int i = 0; i < distance; ++i) {
            final ExplorationMapCell next = decoder.nextCellByDirection(current, moveDirection).orElse(null);

            if (next == null || !mount.inPark(next)) {
                break;
            }

            if (mateOn(mount, next)) {
                break;
            }

            final MountParkItem item = itemService.get(map.id(), next.id());

            if (item != null) {
                blocking = item;
                break;
            }

            path.add(new PathStep<>(next, moveDirection));
            current = next;
        }

        if (path.size() > 1) {
            mount.setCell(current.id());
            map.dispatch(new CreatureMoving(mount, path));
        }

        // The items are used only at the end of a move
        if (path.size() > 1) {
            endMove(mount, current, moveDirection, blocking, path.size() - 1);
        }
    }

    /**
     * The mount has moved : it uses the items around it if it is stopped by an item
     *
     * @param blocking The item which has stopped the mount, or null if the mount has walked the whole distance
     */
    private void endMove(ParkMount mount, ExplorationMapCell cell, Direction direction, @Nullable MountParkItem blocking, int steps) {
        final ExplorationMap map = mount.map();
        final MountParkItem front = blocking != null ? blocking : new Decoder<>(map).nextCellByDirection(cell, direction)
            .map(next -> itemService.get(map.id(), next.id()))
            .orElse(null)
        ;

        if (front != null) {
            touchAround(mount, cell, front, moveDuration(direction, steps));
        }
    }

    /**
     * Duration of the move on the client, in milliseconds
     * The client walks a diagonal cell in about 500ms, an horizontal cell in about 760ms, and a vertical cell in about 450ms
     */
    private static long moveDuration(Direction direction, int steps) {
        final long stepDuration;

        switch (direction) {
            case EAST:
            case WEST:
                stepDuration = 760;
                break;

            case NORTH:
            case SOUTH:
                stepDuration = 450;
                break;

            default:
                stepDuration = 500;
        }

        return stepDuration * steps + ITEM_ANIMATION_MARGIN;
    }

    /**
     * The mount is stopped by an item : it touches all the items around it
     * So items placed in U around the mount are all used at the same time
     */
    private void touchAround(ParkMount mount, ExplorationMapCell cell, MountParkItem blocking, long delay) {
        final ExplorationMap map = mount.map();

        // A tired mount refuses to use the items : it shows the rest animation
        if (mount.mount().entity().tiredness() >= GameMount.MAX_TIREDNESS) {
            executor.schedule(() -> map.send(new ParkMountEmote(mount.id(), REST_EMOTE)), delay, TimeUnit.MILLISECONDS);
            return;
        }

        final Decoder<ExplorationMapCell> decoder = new Decoder<>(map);
        final List<MountParkItem> items = new ArrayList<>();
        final List<Integer> touched = new ArrayList<>();

        items.add(blocking);

        for (Direction direction : Direction.restrictedDirections()) {
            final ExplorationMapCell around = decoder.nextCellByDirection(cell, direction).orElse(null);
            final MountParkItem item = around == null ? null : itemService.get(map.id(), around.id());

            if (item != null && item != blocking) {
                items.add(item);
            }
        }

        for (MountParkItem item : items) {
            if (touch(mount, item)) {
                touched.add(item.cellId());
            }
        }

        // Play the items animation when the mount is arrived
        for (int touchedCell : touched) {
            executor.schedule(() -> map.send(new ObjectExternalFrame(touchedCell, ITEM_ANIMATION_FRAME)), delay, TimeUnit.MILLISECONDS);
        }
    }

    /**
     * The mount touches a breeding item : apply the item effect, and wear the item
     *
     * @return true if the mount has touched the item, false if it is too tired
     */
    private boolean touch(ParkMount parkMount, MountParkItem item) {
        final BreedingItemType type = BreedingItemType.byItem(item.itemTemplateId());
        final GameMount mount = parkMount.mount();

        if (type == null || mount.entity().tiredness() >= GameMount.MAX_TIREDNESS) {
            return false;
        }

        final int size = mount.size();

        type.touch(mount.entity(), item.durability() > 0 ? item.maxDurability() : 0);
        mountService.save(mount);
        itemService.wear(parkMount.map(), item);

        // The mount has grown : display it again
        if (mount.size() != size) {
            parkMount.map().remove(parkMount);
            parkMount.map().add(parkMount);
        }

        return true;
    }

    /**
     * Display the mounts stored into the loaded park map
     */
    private void load(ExplorationMap map) {
        final List<Mount> entities = stored().remove(map.id());

        if (entities == null) {
            return;
        }

        final MountPark park = parkRepository.all().stream()
            .filter(entity -> entity.mapId() == map.id())
            .findFirst()
            .orElseGet(() -> new MountPark(map.id(), 0, 0, 0))
        ;

        for (Mount entity : entities) {
            final GameMount mount = mountService.find(entity.id());

            if (mount != null) {
                display(map, park.mountCell(), park.cells(), mount, ownerName(entity.ownerId()));
            }
        }
    }

    /**
     * Try to mate with the mount on the given cell
     *
     * @return true if the mounts have mated
     */
    private boolean mateOn(ParkMount mount, ExplorationMapCell cell) {
        final ParkMount other = mountAt(mount.map(), cell.id());

        return other != null && mate(mount, other);
    }

    /**
     * Get the mount on the given cell of the park
     */
    private @Nullable ParkMount mountAt(ExplorationMap map, int cell) {
        for (ParkMount mount : mounts.values()) {
            if (mount.map() == map && mount.cell().id() == cell) {
                return mount;
            }
        }

        return null;
    }

    /**
     * Two mounts meet : the female is fecundated if both are fecundable
     * The reproduction animation is played on both mounts
     *
     * @return true if the mounts have mated
     */
    private boolean mate(ParkMount mount, ParkMount other) {
        if (!breedingService.mate(mount.mount(), other.mount())) {
            return false;
        }

        final ExplorationMap map = mount.map();

        executor.schedule(
            () -> {
                map.send(new ParkMountEmote(mount.id(), REPRODUCTION_EMOTE));
                map.send(new ParkMountEmote(other.id(), REPRODUCTION_EMOTE));
            },
            ITEM_ANIMATION_DELAY,
            TimeUnit.MILLISECONDS
        );

        return true;
    }

    /**
     * Save the cells of the mounts into the parks
     * The cells are not saved on each move, so they are saved when the server stops
     */
    private void saveAll() {
        for (ParkMount mount : mounts.values()) {
            mountService.save(mount.mount());
        }
    }

    private void display(ExplorationMap map, int mountCell, int[] cells, GameMount mount, String ownerName) {
        final int savedCell = mount.entity().parkCell();
        final int cell = savedCell >= 0 && savedCell < map.size() && free(map, savedCell) ? savedCell : cell(map, mountCell, cells);
        final ParkMount parkMount = new ParkMount(mount, ownerName, map, cell, cells);

        mounts.put(mount.id(), parkMount);
        map.add(parkMount);
    }

    /**
     * Get the cell where the mount appears : the mount cell of the park, in front of the door
     * If the cell is blocked by a breeding item, the nearest free cell of the park is used
     */
    private int cell(ExplorationMap map, int mountCell, int[] cells) {
        if (mountCell < 0 || mountCell >= map.size()) {
            return 0;
        }

        if (free(map, mountCell)) {
            return mountCell;
        }

        final ExplorationMapCell spawn = map.get(mountCell);
        int nearest = mountCell;
        int nearestDistance = Integer.MAX_VALUE;

        for (int cell : cells) {
            if (cell < 0 || cell >= map.size() || !free(map, cell)) {
                continue;
            }

            final int distance = spawn.coordinate().distance(map.get(cell));

            if (distance < nearestDistance) {
                nearest = cell;
                nearestDistance = distance;
            }
        }

        return nearest;
    }

    /**
     * Check if the cell is walkable, and not blocked by a breeding item
     */
    private boolean free(ExplorationMap map, @IndexFor("#1") int cell) {
        return map.get(cell).walkable() && itemService.get(map.id(), cell) == null;
    }

    private String ownerName(int ownerId) {
        try {
            return playerRepository.get(new Player(ownerId)).name();
        } catch (RuntimeException e) {
            return "";
        }
    }

    /**
     * Get the mounts stored in parks, by park map
     * Loaded once, and consumed when the maps are loaded
     */
    private synchronized Map<Integer, List<Mount>> stored() {
        if (stored != null) {
            return stored;
        }

        final Map<Integer, List<Mount>> byMap = new HashMap<>();

        for (Mount mount : repository.byLocation(configuration.id(), Mount.LOCATION_PARK)) {
            byMap.computeIfAbsent(mount.parkMapId(), id -> new ArrayList<>()).add(mount);
        }

        return stored = Collections.synchronizedMap(byMap);
    }
}
