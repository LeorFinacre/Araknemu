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

package fr.quatrevieux.araknemu.game.conquest;

import fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException;
import fr.quatrevieux.araknemu.core.event.Dispatcher;
import fr.quatrevieux.araknemu.core.event.EventsSubscriber;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.living.entity.conquest.ConquestVillageOwner;
import fr.quatrevieux.araknemu.data.living.entity.conquest.Prism;
import fr.quatrevieux.araknemu.data.living.repository.conquest.ConquestVillageOwnerRepository;
import fr.quatrevieux.araknemu.data.living.repository.conquest.PrismRepository;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.data.world.entity.conquest.ConquestVillage;
import fr.quatrevieux.araknemu.data.world.repository.conquest.ConquestVillageRepository;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.PreloadableService;
import fr.quatrevieux.araknemu.game.conquest.event.TerritoryAlignmentChanged;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.area.AreaService;
import fr.quatrevieux.araknemu.game.exploration.area.ExplorationSubArea;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.exploration.map.event.MapLoaded;
import fr.quatrevieux.araknemu.game.fight.type.PvmType;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.PlayerService;
import fr.quatrevieux.araknemu.game.player.alignment.DishonorSanction;
import fr.quatrevieux.araknemu.game.player.alignment.PlayerAlignment;
import fr.quatrevieux.araknemu.network.game.out.area.SubAreaAlignmentChanged;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import org.apache.logging.log4j.Logger;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.checker.nullness.util.NullnessUtil;
import org.checkerframework.common.value.qual.IntRange;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Handle the conquest of the subareas by the prisms of the alignments
 *
 * A prism gives its alignment to its subarea : the subarea alignment is updated, and the online players are notified.
 * The prisms are owned by the game server : each server has its own conquest state.
 */
public final class ConquestService implements PreloadableService, EventsSubscriber {
    /**
     * Item template id of the "Prisme de conquête"
     */
    public static final int PRISM_ITEM = 8990;

    /**
     * Delay of the PvP mode, and of the alignment of a neighbour subarea, required to place a prism
     */
    public static final Duration PLACEMENT_DELAY = Duration.ofMinutes(5);

    /**
     * Number of subareas which can be captured for each owned conquest village
     */
    public static final int SUBAREAS_BY_VILLAGE = 17;

    /**
     * Maximum territory bonus, in percent
     */
    public static final int MAX_BONUS = 25;

    /**
     * Balance when no player is counted
     */
    public static final double DEFAULT_BALANCE = 50;

    private final PrismRepository repository;
    private final ConquestVillageRepository villageRepository;
    private final ConquestVillageOwnerRepository villageOwnerRepository;
    private final AreaService areaService;
    private final PlayerService playerService;
    private final ExplorationMapService mapService;
    private final GameConfiguration configuration;

    /**
     * The prisms, indexed by the subarea id
     */
    private final Map<Integer, Prism> prisms = new ConcurrentHashMap<>();

    /**
     * The prisms displayed on the maps, indexed by the map id
     */
    private final Map<Integer, GamePrism> prismsByMap = new ConcurrentHashMap<>();

    /**
     * The conquest villages, indexed by the village id
     */
    private final Map<Integer, Village> villages = new ConcurrentHashMap<>();

    /**
     * The conquest villages, indexed by the id of each of their subareas
     */
    private final Map<Integer, Village> villagesBySubArea = new ConcurrentHashMap<>();
    private final Dispatcher dispatcher;

    public ConquestService(PrismRepository repository, ConquestVillageRepository villageRepository, ConquestVillageOwnerRepository villageOwnerRepository, AreaService areaService, PlayerService playerService, ExplorationMapService mapService, GameConfiguration configuration, Dispatcher dispatcher) {
        this.dispatcher = dispatcher;
        this.repository = repository;
        this.villageRepository = villageRepository;
        this.villageOwnerRepository = villageOwnerRepository;
        this.areaService = areaService;
        this.playerService = playerService;
        this.mapService = mapService;
        this.configuration = configuration;
    }

    @Override
    public void preload(Logger logger) {
        logger.info("Loading prisms...");

        prisms.clear();
        prismsByMap.clear();

        for (Prism prism : repository.byServer(configuration.id())) {
            final ExplorationSubArea subArea;

            try {
                subArea = areaService.get(prism.subAreaId());
            } catch (EntityNotFoundException e) {
                logger.warn("The subarea {} of the prism {} is not found : the prism is ignored", prism.subAreaId(), prism.id());
                continue;
            }

            if (prisms.putIfAbsent(subArea.id(), prism) != null) {
                logger.warn("The subarea {} has several prisms : the prism {} is ignored", subArea.id(), prism.id());
                continue;
            }

            subArea.setConqueror(prism.alignment());
            prismsByMap.put(prism.position().map(), new GamePrism(prism));
        }

        logger.info("{} prisms loaded", prisms.size());

        loadVillages(logger);
    }

    @Override
    public String name() {
        return "conquest";
    }

    @Override
    public Listener[] listeners() {
        return new Listener[] {
            new Listener<MapLoaded>() {
                @Override
                public void on(MapLoaded event) {
                    final GamePrism prism = prismsByMap.get(event.map().id());

                    if (prism != null) {
                        prism.join(event.map());
                    }
                }

                @Override
                public Class<MapLoaded> event() {
                    return MapLoaded.class;
                }
            },
        };
    }

    /**
     * Get the prism placed into the subarea
     *
     * @return The prism, or null if the subarea has no prism
     */
    public @Nullable Prism prism(ExplorationSubArea subArea) {
        return prisms.get(subArea.id());
    }

    /**
     * Get the prism creature placed into the subarea
     *
     * @return The prism, or null if the subarea has no prism
     */
    public @Nullable GamePrism gamePrism(ExplorationSubArea subArea) {
        final Prism prism = prisms.get(subArea.id());

        if (prism != null) {
            return prismsByMap.get(prism.position().map());
        }

        // The heart of a conquest village
        final Village village = villagesBySubArea.get(subArea.id());

        return village != null && village.prismRoom() == subArea ? village.heart() : null;
    }

    /**
     * Place a prism of the given alignment into the subarea
     * The subarea takes the alignment of the prism, and all the online players are notified
     *
     * @param subArea The subarea to conquer. Must be conquerable and without prism.
     * @param alignment The alignment of the prism. Must be an alignment which can conquer subareas.
     * @param position The position of the prism. Must be a map of the subarea.
     * @param grade The grade of the prism : the alignment grade of the player who places it
     *
     * @return The created prism
     *
     * @throws IllegalArgumentException When the subarea or the alignment is not valid
     *
     * @see ConquestService#canConquer(Alignment)
     */
    public synchronized Prism place(ExplorationSubArea subArea, Alignment alignment, Position position, @IntRange(from = 1, to = 10) int grade) {
        if (!subArea.conquestable()) {
            throw new IllegalArgumentException("The subarea " + subArea.id() + " cannot be conquered");
        }

        if (!canConquer(alignment)) {
            throw new IllegalArgumentException("The alignment " + alignment + " cannot conquer subareas");
        }

        if (prisms.containsKey(subArea.id())) {
            throw new IllegalArgumentException("The subarea " + subArea.id() + " has already a prism");
        }

        final Prism prism = repository.add(new Prism(-1, configuration.id(), alignment, subArea.id(), position, Instant.now(), grade));

        prisms.put(subArea.id(), prism);
        subArea.setConqueror(alignment);

        final GamePrism gamePrism = new GamePrism(prism);
        final ExplorationMap map = loadMap(position.map());

        prismsByMap.put(position.map(), gamePrism);

        if (map != null) {
            gamePrism.join(map);
        }

        playerService.send(new SubAreaAlignmentChanged(subArea, false));
        dispatcher.dispatch(new TerritoryAlignmentChanged(Collections.singleton(subArea)));

        return prism;
    }

    /**
     * Remove the prism of the subarea
     * The subarea takes back its default alignment, and all the online players are notified
     *
     * @return false if the subarea has no prism
     */
    public synchronized boolean remove(ExplorationSubArea subArea) {
        final Prism prism = prisms.remove(subArea.id());

        if (prism == null) {
            return false;
        }

        repository.delete(prism);
        subArea.setConqueror(null);

        final GamePrism gamePrism = prismsByMap.remove(prism.position().map());

        if (gamePrism != null) {
            gamePrism.leave();
        }

        playerService.send(new SubAreaAlignmentChanged(subArea, false));
        dispatcher.dispatch(new TerritoryAlignmentChanged(Collections.singleton(subArea)));

        return true;
    }

    /**
     * Place a prism with the conquest prism item, on the current cell of the player
     *
     * The rules (client lang ERROR_146 to ERROR_153, and the description of the item) :
     * - the player must be a bontarian or a brakmarian without dishonor, with the PvP mode enabled since 5 minutes
     * - aggressions must be possible on the map
     * - the subarea must be conquerable, without prism
     * - the subarea must be next to a subarea of the player alignment since 5 minutes
     * - the alignment must own enough conquest villages to capture another subarea
     * - the balance of the subarea must be favourable to the alignment
     *
     * An error is sent to the player when the prism cannot be placed
     *
     * @return true if the prism is placed, so the item must be consumed
     */
    public boolean placeFromItem(ExplorationPlayer player) {
        final Error error = placementError(player);

        if (error != null) {
            player.send(error);
            return false;
        }

        final PlayerAlignment alignment = player.player().properties().alignment();

        // The grade of the prism is the grade of the player at the moment of the placement
        place(NullnessUtil.castNonNull(player.map()).subArea(), alignment.side(), player.position(), Math.max(1, alignment.grade()));

        return true;
    }

    /**
     * Check if the player can place a prism with the conquest prism item
     *
     * @return The error to send, or null if the prism can be placed
     *
     * @see ConquestService#placeFromItem(ExplorationPlayer)
     */
    private synchronized @Nullable Error placementError(ExplorationPlayer player) {
        final PlayerAlignment playerAlignment = player.player().properties().alignment();
        final Error playerError = playerPlacementError(playerAlignment);

        if (playerError != null) {
            return playerError;
        }

        final Alignment alignment = playerAlignment.side();
        final ExplorationMap map = player.map();

        if (map == null || !map.canLaunchFight()) {
            return Error.cantPlacePrismOnMap();
        }

        final ExplorationSubArea subArea = map.subArea();

        if (!subArea.conquestable()) {
            return Error.cantPlacePrismInSubArea();
        }

        if (prisms.containsKey(subArea.id())) {
            return Error.prismAlreadyInSubArea();
        }

        if (!isNextTo(subArea, alignment, PLACEMENT_DELAY)) {
            return Error.cantPlacePrismInSubArea();
        }

        if (owned(alignment) >= possible(alignment)) {
            return Error.notEnoughBaseTerritories();
        }

        if (territoryBalance(alignment, subArea) <= DEFAULT_BALANCE) {
            return Error.prismTooManyEnemies();
        }

        return null;
    }

    /**
     * Check if the player alignment allows to place a prism : bontarian or brakmarian, without dishonor, and PvP mode enabled since 5 minutes
     *
     * @return The error to send, or null if the player can place a prism
     */
    private static @Nullable Error playerPlacementError(PlayerAlignment alignment) {
        if (!canConquer(alignment.side()) || alignment.sanctioned(DishonorSanction.PRISM)) {
            return Error.cantPlacePrismInSubArea();
        }

        if (alignment.pvpEnabledDuration().compareTo(PLACEMENT_DELAY) < 0) {
            return Error.prismRequiresWings();
        }

        return null;
    }

    /**
     * Check if the subarea is next to a subarea of the alignment, owned since at least the given delay
     * The subareas aligned by default (like the cities) are allied since ever
     *
     * @param subArea The subarea to check
     * @param alignment The alignment of the neighbour
     * @param since The minimal duration of the alignment of the neighbour. Use zero to ignore.
     */
    public boolean isNextTo(ExplorationSubArea subArea, Alignment alignment, Duration since) {
        final Instant limit = Instant.now().minus(since);

        for (int neighbourId : subArea.neighbours()) {
            final ExplorationSubArea neighbour;

            try {
                neighbour = areaService.get(neighbourId);
            } catch (EntityNotFoundException e) {
                continue;
            }

            if (neighbour.alignment() != alignment) {
                continue;
            }

            final Prism prism = prisms.get(neighbour.id());
            final Village village = villagesBySubArea.get(neighbour.id());
            final Instant alliedSince = prism != null ? prism.placedDate() : village != null ? village.ownerSince() : Instant.EPOCH;

            if (!alliedSince.isAfter(limit)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Get all the subareas which can be conquered, ordered by id
     */
    public Collection<ExplorationSubArea> conquestableSubAreas() {
        return areaService.list().stream()
            .filter(ExplorationSubArea::conquestable)
            .sorted(Comparator.comparingInt(ExplorationSubArea::id))
            .toList()
        ;
    }

    /**
     * Count the conquerable subareas owned by the alignment
     */
    public @NonNegative int owned(Alignment alignment) {
        int owned = 0;

        for (ExplorationSubArea subArea : conquestableSubAreas()) {
            if (subArea.alignment() == alignment) {
                ++owned;
            }
        }

        return owned;
    }

    /**
     * Get all the conquest villages, ordered by id
     */
    public Collection<Village> villages() {
        return villages.values().stream()
            .sorted(Comparator.comparingInt(Village::id))
            .toList()
        ;
    }

    /**
     * Get the conquest village which contains the subarea
     *
     * @return The village, or null if the subarea is not part of a village
     */
    public @Nullable Village village(ExplorationSubArea subArea) {
        return villagesBySubArea.get(subArea.id());
    }

    /**
     * Count the conquest villages owned by the alignment
     */
    public @NonNegative int ownedVillages(Alignment alignment) {
        int owned = 0;

        for (Village village : villages.values()) {
            if (village.owner() == alignment) {
                ++owned;
            }
        }

        return owned;
    }

    /**
     * Change the owner of a conquest village
     * All the subareas of the village take the new alignment, and all the online players are notified
     *
     * @param village The village
     * @param owner The new owner. Must be bontarian, brakmarian or neutral.
     *
     * @throws IllegalArgumentException When the alignment cannot own a village
     */
    public synchronized void changeVillageOwner(Village village, Alignment owner) {
        if (!canOwnVillage(owner)) {
            throw new IllegalArgumentException("The alignment " + owner + " cannot own a village");
        }

        final Instant now = Instant.now();

        villageOwnerRepository.save(new ConquestVillageOwner(configuration.id(), village.id(), owner, now));
        village.setOwner(owner, now);

        final GamePrism heart = village.heart();

        // Display the new heart : loading the map displays it if the map was not loaded yet
        if (heart != null) {
            try {
                final ExplorationMap map = mapService.load(heart.position().map());

                if (heart.map() == null) {
                    heart.join(map);
                }
            } catch (EntityNotFoundException e) {
                // The map of the heart is not found : the heart is not displayed
            }
        }

        for (ExplorationSubArea subArea : village.subAreas()) {
            playerService.send(new SubAreaAlignmentChanged(subArea, false));
        }

        dispatcher.dispatch(new TerritoryAlignmentChanged(village.subAreas()));
    }

    /**
     * Maximum number of subareas the alignment can own
     * Only the bontarians and the brakmarians can capture subareas
     * Each conquest village owned by the alignment allows to capture 17 subareas
     */
    public @NonNegative int possible(Alignment alignment) {
        return canConquer(alignment) ? SUBAREAS_BY_VILLAGE * ownedVillages(alignment) : 0;
    }

    /**
     * Balance of a territory (conquerable subarea) for the alignment
     *
     * It's the percentage of the players of the alignment among the players of the two alignments present into the territory.
     * When no player is counted into the territory, the balance is 50% (statu quo).
     *
     * @return The balance, between 0 and 100
     *
     * @see ConquestService#counted(GamePlayer) for the counted players
     */
    public double territoryBalance(Alignment alignment, ExplorationSubArea subArea) {
        final Presence presence = presences().get(subArea.id());

        return presence != null ? presence.balance(alignment) : DEFAULT_BALANCE;
    }

    /**
     * Balance of the world for the alignment
     *
     * It's the average of the balances of the territories, only for the territories where players are counted.
     * When no player is counted, the balance is 50% (statu quo).
     *
     * @return The balance, between 0 and 100
     *
     * @see ConquestService#territoryBalance(Alignment, ExplorationSubArea)
     */
    public double worldBalance(Alignment alignment) {
        final Collection<Presence> presences = presences().values();

        if (presences.isEmpty()) {
            return DEFAULT_BALANCE;
        }

        double sum = 0;

        for (Presence presence : presences) {
            sum += presence.balance(alignment);
        }

        return sum / presences.size();
    }

    /**
     * The territory bonus of the alignment, in percent
     * This bonus applies on the experience, the drops and the harvests
     *
     * @see ConquestService#bonus(double)
     */
    public @NonNegative int bonus(Alignment alignment) {
        return bonus(worldBalance(alignment));
    }

    /**
     * Check if the alignment can place prisms
     * Only the Bontarians and the Brakmarians take part into the conquest
     */
    public static boolean canConquer(Alignment alignment) {
        return alignment == Alignment.BONTARIAN || alignment == Alignment.BRAKMARIAN;
    }

    /**
     * The territory bonus, in percent, given by the world balance of the alignment
     * The lower the balance is, the higher the bonus is : from +2% (balance of 83% to 100%) to +25% (balance of 10% or less)
     *
     * The bonus table of Dofus 1.29 follows the formula : ceil(250 / balance) - 1
     * For example : 50% gives +4%, 25% gives +9%, 20% gives +12%
     *
     * @param balance The world balance, between 0 and 100
     */
    public static @NonNegative int bonus(double balance) {
        if (balance <= 0) {
            return MAX_BONUS;
        }

        return Math.max(0, Math.min(MAX_BONUS, (int) Math.ceil(250 / balance) - 1));
    }

    /**
     * Multiplier of the territory bonus, depending on the alignment grade
     * Grades 1 to 3 : x1, 4 to 6 : x2, 7 to 9 : x3, and 10 : x4
     */
    public static @Positive int rankMultiplier(int grade) {
        return Math.max(1, (grade + 2) / 3);
    }

    /**
     * Load the conquest villages and their owner
     * When a village has no owner on the game server, its default alignment is saved as owner
     */
    private void loadVillages(Logger logger) {
        logger.info("Loading conquest villages...");

        villages.clear();
        villagesBySubArea.clear();

        final Map<Integer, ConquestVillageOwner> owners = new HashMap<>();

        for (ConquestVillageOwner owner : villageOwnerRepository.byServer(configuration.id())) {
            owners.put(owner.villageId(), owner);
        }

        for (ConquestVillage entity : villageRepository.all()) {
            final Village village = createVillage(logger, entity, owners.get(entity.id()));

            if (village == null) {
                continue;
            }

            villages.put(village.id(), village);

            for (ExplorationSubArea subArea : village.subAreas()) {
                villagesBySubArea.put(subArea.id(), village);
            }
        }

        logger.info("{} conquest villages loaded", villages.size());
    }

    private @Nullable Village createVillage(Logger logger, ConquestVillage entity, @Nullable ConquestVillageOwner savedOwner) {
        final List<ExplorationSubArea> subAreas = new ArrayList<>();
        ExplorationSubArea prismRoom = null;

        for (int subAreaId : entity.subAreas()) {
            try {
                final ExplorationSubArea subArea = areaService.get(subAreaId);

                subAreas.add(subArea);

                if (subAreaId == entity.id()) {
                    prismRoom = subArea;
                }
            } catch (EntityNotFoundException e) {
                logger.warn("The subarea {} of the conquest village {} is not found : the subarea is ignored", subAreaId, entity.id());
            }
        }

        if (prismRoom == null) {
            logger.warn("The prism room of the conquest village {} is not a subarea of the village : the village is ignored", entity.id());
            return null;
        }

        ConquestVillageOwner owner = savedOwner;

        if (owner == null || !canOwnVillage(owner.alignment())) {
            owner = new ConquestVillageOwner(
                configuration.id(),
                entity.id(),
                canOwnVillage(entity.defaultAlignment()) ? entity.defaultAlignment() : Alignment.NEUTRAL,
                Instant.now()
            );

            if (savedOwner == null) {
                villageOwnerRepository.add(owner);
            } else {
                villageOwnerRepository.save(owner);
            }
        }

        final Village village = new Village(entity, configuration.id(), prismRoom, Collections.unmodifiableList(subAreas), owner.alignment(), owner.captureDate());

        village.setOwner(owner.alignment(), owner.captureDate());

        return village;
    }

    /**
     * Check if the alignment can own a conquest village : bontarian, brakmarian or neutral
     */
    private static boolean canOwnVillage(Alignment alignment) {
        return alignment == Alignment.NEUTRAL || canConquer(alignment);
    }

    /**
     * Check if the player is counted into the balance of the territories
     *
     * Only the Bontarians and the Brakmarians with the PvP enabled are counted, if they do not fight monsters,
     * and if they are on a map where an aggression is possible.
     *
     * @return The subarea where the player is counted, or null if the player is not counted
     */
    private @Nullable ExplorationSubArea counted(GamePlayer player) {
        final PlayerAlignment alignment = player.properties().alignment();

        if (!canConquer(alignment.side()) || !alignment.pvpEnabled()) {
            return null;
        }

        final ExplorationMap map;

        if (player.isExploring()) {
            map = player.exploration().map();
        } else if (player.isFighting()) {
            if (player.fighter().fight().type() instanceof PvmType) {
                return null;
            }

            map = loadMap(player.position().map());
        } else {
            return null;
        }

        if (map == null || !map.canLaunchFight() || !map.subArea().conquestable()) {
            return null;
        }

        return map.subArea();
    }

    private @Nullable ExplorationMap loadMap(@NonNegative int mapId) {
        try {
            return mapService.load(mapId);
        } catch (EntityNotFoundException e) {
            return null;
        }
    }

    /**
     * Count the players of each alignment, by territory
     * Only the territories with at least one counted player are returned
     */
    private Map<Integer, Presence> presences() {
        final Map<Integer, Presence> presences = new HashMap<>();

        for (GamePlayer player : playerService.online()) {
            final ExplorationSubArea subArea = counted(player);

            if (subArea != null) {
                presences.computeIfAbsent(subArea.id(), id -> new Presence()).add(player.properties().alignment().side());
            }
        }

        return presences;
    }

    /**
     * Counted players of the two alignments into a territory
     */
    private static final class Presence {
        private @NonNegative int bontarians = 0;
        private @NonNegative int brakmarians = 0;

        private void add(Alignment alignment) {
            if (alignment == Alignment.BONTARIAN) {
                ++bontarians;
            } else {
                ++brakmarians;
            }
        }

        private double balance(Alignment alignment) {
            final int total = bontarians + brakmarians;
            final int count = alignment == Alignment.BONTARIAN ? bontarians : alignment == Alignment.BRAKMARIAN ? brakmarians : 0;

            return total == 0 ? DEFAULT_BALANCE : count * 100.0 / total;
        }
    }
}
