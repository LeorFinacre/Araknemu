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

package fr.quatrevieux.araknemu.game.exploration.waypoint;

import fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException;
import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.living.entity.player.Player;
import fr.quatrevieux.araknemu.data.living.entity.player.PlayerWaypoint;
import fr.quatrevieux.araknemu.data.living.repository.player.PlayerWaypointRepository;
import fr.quatrevieux.araknemu.data.world.entity.environment.MapTemplate;
import fr.quatrevieux.araknemu.data.world.entity.environment.Waypoint;
import fr.quatrevieux.araknemu.data.world.repository.environment.MapTemplateRepository;
import fr.quatrevieux.araknemu.data.world.repository.environment.WaypointRepository;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.PreloadableService;
import fr.quatrevieux.araknemu.game.exploration.area.AreaService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import org.apache.logging.log4j.Logger;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Handle zaaps and zaapis
 */
public final class WaypointService implements PreloadableService {
    /**
     * Cost of a travel with a zaapi
     */
    public static final int ZAAPI_COST = 20;

    /**
     * Cost of a travel with a zaapi for a player of the city alignment
     */
    public static final int ZAAPI_ALIGNED_COST = 10;

    /**
     * Zaapis are forbidden from this number of dishonor points
     */
    public static final int ZAAPI_MAX_DISHONOR = 2;

    /**
     * Error message "Your dishonor does not allow you to do this action"
     */
    public static final int DISHONOR_ERROR = 83;

    private final WaypointRepository repository;
    private final PlayerWaypointRepository playerWaypointRepository;
    private final MapTemplateRepository mapRepository;
    private final AreaService areaService;
    private final GameConfiguration.PlayerConfiguration configuration;

    private final Map<Integer, GameWaypoint> zaaps = new ConcurrentHashMap<>();
    private final Map<Integer, GameWaypoint> zaapis = new ConcurrentHashMap<>();
    private volatile boolean loaded = false;

    public WaypointService(WaypointRepository repository, PlayerWaypointRepository playerWaypointRepository, MapTemplateRepository mapRepository, AreaService areaService, GameConfiguration.PlayerConfiguration configuration) {
        this.repository = repository;
        this.playerWaypointRepository = playerWaypointRepository;
        this.mapRepository = mapRepository;
        this.areaService = areaService;
        this.configuration = configuration;
    }

    @Override
    public void preload(Logger logger) {
        logger.info("Loading waypoints...");
        load();
        logger.info("{} zaaps and {} zaapis loaded", zaaps.size(), zaapis.size());
    }

    @Override
    public String name() {
        return "map.waypoint";
    }

    /**
     * Get a zaap by its map
     *
     * @return The zaap, or null if there is no zaap on the map
     */
    public @Nullable GameWaypoint zaap(int mapId) {
        load();

        return zaaps.get(mapId);
    }

    /**
     * Get a zaapi by its map
     *
     * @return The zaapi, or null if there is no zaapi on the map
     */
    public @Nullable GameWaypoint zaapi(int mapId) {
        load();

        return zaapis.get(mapId);
    }

    /**
     * Get the cost of a travel by zaapi
     * The players of the city alignment pay half the price
     *
     * @param player The player alignment
     * @param city The alignment of the zaapi subarea
     */
    public static @Positive int zaapiCost(Alignment player, Alignment city) {
        return isCity(city) && player == city ? ZAAPI_ALIGNED_COST : ZAAPI_COST;
    }

    /**
     * Check if a player of the given alignment can use the zaapis of the city
     * The zaapis of Bonta are forbidden to the Brakmarians, and those of Brakmar to the Bontarians
     *
     * @param player The player alignment
     * @param city The alignment of the zaapi subarea
     */
    public static boolean canUseZaapi(Alignment player, Alignment city) {
        return !isCity(city) || !isCity(player) || player == city;
    }

    private static boolean isCity(Alignment alignment) {
        return alignment == Alignment.BONTARIAN || alignment == Alignment.BRAKMARIAN;
    }

    /**
     * Get all zaapis of an area (i.e. a city)
     */
    public Collection<GameWaypoint> zaapis(int areaId) {
        load();

        return zaapis.values().stream()
            .filter(zaapi -> zaapi.areaId() == areaId)
            .collect(Collectors.toList())
        ;
    }

    /**
     * Get the zaaps known by the player
     */
    public Collection<GameWaypoint> knownZaaps(GamePlayer player) {
        load();

        if (configuration.allZaapsKnown()) {
            return Collections.unmodifiableCollection(zaaps.values());
        }

        final List<GameWaypoint> known = new ArrayList<>();

        for (PlayerWaypoint waypoint : playerWaypointRepository.byPlayer(new Player(player.id()))) {
            final GameWaypoint zaap = zaaps.get(waypoint.mapId());

            if (zaap != null) {
                known.add(zaap);
            }
        }

        return known;
    }

    /**
     * Check if the player knows the zaap
     */
    public boolean knows(GamePlayer player, GameWaypoint zaap) {
        return configuration.allZaapsKnown() || playerWaypointRepository.has(new PlayerWaypoint(player.id(), zaap.mapId()));
    }

    /**
     * Memorize the zaap for the player
     *
     * @return true if the zaap is new for the player
     */
    public boolean memorize(GamePlayer player, GameWaypoint zaap) {
        if (knows(player, zaap)) {
            return false;
        }

        playerWaypointRepository.add(new PlayerWaypoint(player.id(), zaap.mapId()));

        return true;
    }

    private void load() {
        if (loaded) {
            return;
        }

        synchronized (this) {
            if (loaded) {
                return;
            }

            for (Waypoint waypoint : repository.all()) {
                final GameWaypoint gameWaypoint = create(waypoint);

                if (gameWaypoint == null) {
                    continue;
                }

                if (waypoint.type() == Waypoint.Type.ZAAP) {
                    zaaps.put(waypoint.mapId(), gameWaypoint);
                } else {
                    zaapis.put(waypoint.mapId(), gameWaypoint);
                }
            }

            loaded = true;
        }
    }

    private @Nullable GameWaypoint create(Waypoint waypoint) {
        final MapTemplate map;

        try {
            map = mapRepository.get(waypoint.mapId());
        } catch (EntityNotFoundException e) {
            // The map of the waypoint is not available : ignore the waypoint
            return null;
        }

        return new GameWaypoint(
            waypoint,
            map.geolocation(),
            Objects.requireNonNull(areaService.get(map.subAreaId())).area().id()
        );
    }
}
