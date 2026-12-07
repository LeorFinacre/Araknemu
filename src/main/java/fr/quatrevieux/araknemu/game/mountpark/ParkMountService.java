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

import fr.arakne.utils.value.helper.RandomUtil;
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
import fr.quatrevieux.araknemu.util.Asserter;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.ArrayList;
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
public final class ParkMountService implements EventsSubscriber {
    private final MountService mountService;
    private final MountRepository repository;
    private final PlayerRepository playerRepository;
    private final MountParkRepository parkRepository;
    private final GameConfiguration configuration;
    private final RandomUtil random = new RandomUtil();

    private final Map<Integer, ParkMount> mounts = new ConcurrentHashMap<>();
    private @MonotonicNonNull Map<Integer, List<Mount>> stored;

    public ParkMountService(MountService mountService, MountRepository repository, PlayerRepository playerRepository, MountParkRepository parkRepository, GameConfiguration configuration) {
        this.mountService = mountService;
        this.repository = repository;
        this.playerRepository = playerRepository;
        this.parkRepository = parkRepository;
        this.configuration = configuration;
    }

    @Override
    public Listener[] listeners() {
        return new Listener[] {
            new Listener<MapLoaded>() {
                @Override
                public void on(MapLoaded event) {
                    load(event.map());
                }

                @Override
                public Class<MapLoaded> event() {
                    return MapLoaded.class;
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
        mountService.save(mount);

        return mount;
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

    private void display(ExplorationMap map, int mountCell, int[] cells, GameMount mount, String ownerName) {
        final ParkMount parkMount = new ParkMount(mount, ownerName, map, cell(map, mountCell, cells));

        mounts.put(mount.id(), parkMount);
        map.add(parkMount);
    }

    /**
     * Get a random cell of the park, or the mount cell if the park cells are not known
     */
    private int cell(ExplorationMap map, int mountCell, int[] cells) {
        final List<Integer> walkable = new ArrayList<>();

        for (int cell : cells) {
            if (cell >= 0 && cell < map.size() && map.get(cell).walkable()) {
                walkable.add(cell);
            }
        }

        if (!walkable.isEmpty()) {
            return walkable.get(random.rand(0, Asserter.castNonNegative(walkable.size() - 1)));
        }

        return mountCell < map.size() ? mountCell : 0;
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
