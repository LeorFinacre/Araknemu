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

package fr.quatrevieux.araknemu.game.player.energy;

import fr.arakne.utils.maps.serializer.CellData;
import fr.arakne.utils.value.helper.RandomUtil;
import fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException;
import fr.quatrevieux.araknemu.core.event.EventsSubscriber;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.event.ExplorationPlayerCreated;
import fr.quatrevieux.araknemu.game.exploration.house.GameHouse;
import fr.quatrevieux.araknemu.game.exploration.house.HouseService;
import fr.quatrevieux.araknemu.game.exploration.house.chest.ChestService;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.move.TeleportationTarget;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.exploration.map.cell.Adjacency;
import fr.quatrevieux.araknemu.game.exploration.map.cell.ExplorationMapCell;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.TriggerCell;
import fr.quatrevieux.araknemu.game.exploration.map.event.MapLoaded;
import fr.quatrevieux.araknemu.game.listener.player.energy.ResurrectOnPhoenix;
import fr.quatrevieux.araknemu.game.listener.player.energy.SendEnergyOnGameJoined;
import fr.quatrevieux.araknemu.game.listener.player.energy.StartOfflineRecovery;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.Restrictions;
import fr.quatrevieux.araknemu.game.player.event.PlayerLoaded;
import fr.quatrevieux.araknemu.network.game.out.account.Stats;
import fr.quatrevieux.araknemu.network.game.out.game.ReplaceSprite;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import fr.quatrevieux.araknemu.network.game.out.info.PhoenixPositions;
import fr.quatrevieux.araknemu.network.out.ServerMessage;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Handle the energy of the players: loss on lost fights, death (tomb and ghost), resurrection and recovery
 */
public final class EnergyService implements EventsSubscriber {
    /**
     * Object (layer 2 of the cell) of the phoenix statues
     */
    public static final int PHOENIX_OBJECT = 542;

    /**
     * Restrictions of a dead player (tomb or ghost)
     */
    private static final Restrictions.Restriction[] DEATH_RESTRICTIONS = new Restrictions.Restriction[] {
        Restrictions.Restriction.DENY_ASSAULT,
        Restrictions.Restriction.DENY_CHALLENGE,
        Restrictions.Restriction.DENY_EXCHANGE,
        Restrictions.Restriction.DENY_MERCHANT,
        Restrictions.Restriction.DENY_USE_OBJECT,
        Restrictions.Restriction.DENY_INTERACT_COLLECTOR,
        Restrictions.Restriction.DENY_USE_IO,
        Restrictions.Restriction.DENY_SPEAK_NPC,
        Restrictions.Restriction.DENY_INTERACT_PRISM,
    };

    private final GameConfiguration.EnergyConfiguration configuration;
    private final ExplorationMapService mapService;
    private final HouseService houseService;
    private final ChestService chestService;
    private final GhostCemetery ghostCemetery;

    private volatile @MonotonicNonNull List<Phoenix> phoenixes;
    private volatile @MonotonicNonNull List<ExplorationMap> cemeteries;
    private final RandomUtil random = new RandomUtil();

    public EnergyService(GameConfiguration.EnergyConfiguration configuration, ExplorationMapService mapService, HouseService houseService, ChestService chestService) {
        this(configuration, mapService, houseService, chestService, GhostCemetery.NONE);
    }

    /**
     * @param ghostCemetery Get the forced cemetery of a ghost (i.e. the prison for a prisoner). The nearest cemetery is used if it returns null
     */
    public EnergyService(GameConfiguration.EnergyConfiguration configuration, ExplorationMapService mapService, HouseService houseService, ChestService chestService, GhostCemetery ghostCemetery) {
        this.configuration = configuration;
        this.mapService = mapService;
        this.houseService = houseService;
        this.chestService = chestService;
        this.ghostCemetery = ghostCemetery;
    }

    @Override
    public Listener[] listeners() {
        return new Listener[] {
            new Listener<PlayerLoaded>() {
                @Override
                public void on(PlayerLoaded event) {
                    loaded(event.player());
                }

                @Override
                public Class<PlayerLoaded> event() {
                    return PlayerLoaded.class;
                }
            },
            new Listener<ExplorationPlayerCreated>() {
                @Override
                public void on(ExplorationPlayerCreated event) {
                    explorationStarted(event.player());
                }

                @Override
                public Class<ExplorationPlayerCreated> event() {
                    return ExplorationPlayerCreated.class;
                }
            },
            new Listener<MapLoaded>() {
                @Override
                public void on(MapLoaded event) {
                    if (configuration.phoenixMaps().contains(event.map().id())) {
                        event.map().dispatcher().add(new ResurrectOnPhoenix(EnergyService.this));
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
     * Remove energy points of the player (i.e. after a lost fight)
     * If the energy reaches 0, the player becomes a tomb
     *
     * @param player The player
     * @param points Points to remove
     *
     * @return The removed points
     */
    public @NonNegative int lose(GamePlayer player, @NonNegative int points) {
        final PlayerEnergy energy = player.properties().energy();
        final int removed = energy.remove(points);

        if (removed == 0) {
            return 0;
        }

        player.send(Information.energyLost(removed));

        if (energy.alive() && energy.current() < configuration.lowThreshold()) {
            player.send(ServerMessage.lowEnergy(energy.current()));
        }

        if (player.isExploring()) {
            refresh(player.exploration());

            if (energy.tomb()) {
                player.send(ServerMessage.tomb());
            }
        } else if (!player.isFighting()) {
            player.send(new Stats(player.properties()));
        }

        return removed;
    }

    /**
     * Add energy points to the player (i.e. using an item)
     * Nothing is done if the player is not alive
     *
     * @param player The player
     * @param points Points to add
     *
     * @return The added points
     */
    public @NonNegative int recover(GamePlayer player, @NonNegative int points) {
        final int added = player.properties().energy().add(points);

        if (added > 0) {
            player.send(Information.energyRecovered(added));
            player.send(new Stats(player.scope().properties()));
        }

        return added;
    }

    /**
     * Transform the tomb into a ghost
     *
     * @return false if the player is not a tomb
     */
    public boolean freeSoul(ExplorationPlayer player) {
        if (!player.player().properties().energy().freeSoul()) {
            return false;
        }

        refresh(player);
        player.send(ServerMessage.ghost());
        player.send(new PhoenixPositions(phoenixes(player.map())));
        teleportToCemetery(player);

        return true;
    }

    /**
     * Resurrect the player
     * The player get the configured energy and at least 1 life point
     *
     * @return false if the player is already alive
     */
    public boolean resurrect(ExplorationPlayer player) {
        final GamePlayer gamePlayer = player.player();

        if (!gamePlayer.properties().energy().resurrect(configuration.resurrectionEnergy())) {
            return false;
        }

        if (gamePlayer.properties().life().current() == 0) {
            gamePlayer.properties().life().set(1);
        }

        refresh(player);
        player.send(Information.resurrected());
        player.send(new PhoenixPositions(Collections.emptyList()));

        return true;
    }

    /**
     * Check if the cell is a phoenix statue, or is next to one
     *
     * @param map The map
     * @param cellId The cell to check
     */
    public boolean isNearPhoenix(ExplorationMap map, @NonNegative int cellId) {
        final CellData[] cells = map.template().cells();

        if (cellId >= map.size()) {
            return false;
        }

        for (int other = 0; other < map.size() && other < cells.length; ++other) {
            if (cells[other].layer2().number() == PHOENIX_OBJECT && (other == cellId || Adjacency.adjacent(map.get(cellId), other))) {
                return true;
            }
        }

        return false;
    }

    /**
     * Get all the phoenix statues
     */
    public List<Phoenix> phoenixes() {
        if (phoenixes != null) {
            return phoenixes;
        }

        final List<Phoenix> loaded = new ArrayList<>();

        for (int mapId : configuration.phoenixMaps()) {
            if (mapId < 0) {
                continue;
            }

            try {
                final ExplorationMap map = mapService.load(mapId);
                final CellData[] cells = map.template().cells();

                for (int cellId = 0; cellId < cells.length; ++cellId) {
                    if (cells[cellId].layer2().number() == PHOENIX_OBJECT) {
                        loaded.add(new Phoenix(mapId, cellId, map.geolocation().x(), map.geolocation().y()));
                        break;
                    }
                }
            } catch (EntityNotFoundException e) {
                // Ignore missing maps
            }
        }

        return phoenixes = Collections.unmodifiableList(loaded);
    }

    /**
     * Get the phoenix statues of the same world as the given map (i.e. a ghost of Incarnam cannot reach Amakna)
     *
     * @param map The current map, or null to get all the phoenix statues
     */
    public List<Phoenix> phoenixes(@Nullable ExplorationMap map) {
        if (map == null) {
            return phoenixes();
        }

        return phoenixes().stream()
            .filter(phoenix -> sameWorld(map, mapService.load(phoenix.mapId())))
            .collect(Collectors.toList())
        ;
    }

    /**
     * Check if the two maps are in the same super area
     */
    private static boolean sameWorld(ExplorationMap first, ExplorationMap second) {
        return first.subArea().area().superarea() == second.subArea().area().superarea();
    }

    /**
     * Teleport the ghost on a random free cell of its forced cemetery (see {@link GhostCemetery}), or of the nearest one
     * Nothing is done if there is no cemetery, or no free cell
     */
    private void teleportToCemetery(ExplorationPlayer player) {
        final ExplorationMap current = player.map();
        final ExplorationMap forced = ghostCemetery.cemetery(player);
        final ExplorationMap cemetery = forced != null ? forced : nearestCemetery(current);

        if (cemetery == null) {
            return;
        }

        final List<Integer> cells = new ArrayList<>();

        for (int cellId = 0; cellId < cemetery.size(); ++cellId) {
            final ExplorationMapCell cell = cemetery.get(cellId);

            if (cell.free() && !(cell instanceof TriggerCell)) {
                cells.add(cellId);
            }
        }

        if (cells.isEmpty()) {
            return;
        }

        new TeleportationTarget(cemetery, Math.max(random.of(cells), 0)).apply(player);
    }

    /**
     * Get the cemetery map nearest to the given map, using the world map coordinates
     * Only the cemeteries of the same world are used, unless there is none
     */
    private @Nullable ExplorationMap nearestCemetery(@Nullable ExplorationMap map) {
        ExplorationMap nearest = null;
        long nearestDistance = Long.MAX_VALUE;
        boolean nearestInSameWorld = false;

        for (ExplorationMap cemetery : cemeteries()) {
            if (map == null) {
                return cemetery;
            }

            final long dx = cemetery.geolocation().x() - map.geolocation().x();
            final long dy = cemetery.geolocation().y() - map.geolocation().y();
            final long distance = dx * dx + dy * dy;

            final boolean inSameWorld = sameWorld(map, cemetery);

            if (inSameWorld == nearestInSameWorld ? distance < nearestDistance : inSameWorld) {
                nearest = cemetery;
                nearestDistance = distance;
                nearestInSameWorld = inSameWorld;
            }
        }

        return nearest;
    }

    /**
     * Load the cemetery maps
     */
    private List<ExplorationMap> cemeteries() {
        if (cemeteries != null) {
            return cemeteries;
        }

        final List<ExplorationMap> loaded = new ArrayList<>();

        for (int mapId : configuration.cemeteries().stream().sorted().collect(Collectors.toList())) {
            if (mapId < 0) {
                continue;
            }

            try {
                loaded.add(mapService.load(mapId));
            } catch (EntityNotFoundException e) {
                // Ignore missing maps
            }
        }

        return cemeteries = Collections.unmodifiableList(loaded);
    }

    /**
     * Apply the offline recovery, and register the listeners of the player
     */
    private void loaded(GamePlayer player) {
        final int recovered = applyOfflineRecovery(player);

        player.dispatcher().add(new StartOfflineRecovery(player));
        player.dispatcher().add(new SendEnergyOnGameJoined(player, recovered, configuration.lowThreshold()));
    }

    /**
     * Apply the restrictions of a dead player
     */
    private void explorationStarted(ExplorationPlayer player) {
        final PlayerEnergy energy = player.player().properties().energy();

        if (energy.alive()) {
            return;
        }

        player.player().restrictions().set(DEATH_RESTRICTIONS);
        player.restrictions().refresh();

        if (energy.tomb()) {
            player.send(ServerMessage.tomb());
        } else {
            player.send(new PhoenixPositions(phoenixes(player.map())));
        }
    }

    /**
     * Apply restrictions, refresh the sprite and the stats after a change of the energy state
     */
    private void refresh(ExplorationPlayer player) {
        if (player.player().properties().energy().alive()) {
            player.player().restrictions().unset(DEATH_RESTRICTIONS);
        } else {
            player.player().restrictions().set(DEATH_RESTRICTIONS);
        }

        player.restrictions().refresh();

        final ExplorationMap map = player.map();

        if (map != null) {
            map.send(new ReplaceSprite(player.sprite()));
        }

        player.send(new Stats(player.player().properties()));
    }

    /**
     * Recover the energy according to the time spent offline
     * The recovery is accelerated in the rest places
     *
     * @return The recovered energy points
     */
    private @NonNegative int applyOfflineRecovery(GamePlayer player) {
        final PlayerEnergy energy = player.properties().energy();
        final Instant since = energy.offlineSince();

        if (since == null) {
            return 0;
        }

        energy.setOfflineSince(null);

        final long minutes = Duration.between(since, Instant.now()).toMinutes();
        int perHour = configuration.offlineRecovery();

        if (minutes <= 0 || perHour == 0 || !energy.alive()) {
            return 0;
        }

        if (isRestPlace(player.position(), player.account().id()) || houseService.guildRestPlace(player, player.position().map())) {
            perHour *= configuration.restRecoveryMultiplier();
        }

        return energy.add((int) Math.min(minutes * perHour / 60, energy.max()));
    }

    /**
     * Check if the position is a tavern, a class temple, or the house of the account
     */
    private boolean isRestPlace(Position position, int accountId) {
        final int mapId = position.map();

        if (configuration.restMaps().contains(mapId)) {
            return true;
        }

        final Set<Integer> subAreas = configuration.restSubAreas();

        if (!subAreas.isEmpty()) {
            try {
                if (subAreas.contains(mapService.load(position.map()).subArea().id())) {
                    return true;
                }
            } catch (EntityNotFoundException e) {
                // Ignore missing map
            }
        }

        final GameHouse house = houseService.byAccount(accountId);

        if (house == null) {
            return false;
        }

        return house.indoor(mapId)
            || chestService.byHouse(house).stream().anyMatch(chest -> chest.position().map() == mapId)
        ;
    }
}
