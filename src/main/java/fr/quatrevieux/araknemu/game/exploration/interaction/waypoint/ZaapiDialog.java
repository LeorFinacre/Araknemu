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

package fr.quatrevieux.araknemu.game.exploration.interaction.waypoint;

import fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException;
import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.Interaction;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.move.TeleportationTarget;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.exploration.waypoint.GameWaypoint;
import fr.quatrevieux.araknemu.game.exploration.waypoint.WaypointService;
import fr.quatrevieux.araknemu.network.game.out.waypoint.ZaapiClosed;
import fr.quatrevieux.araknemu.network.game.out.waypoint.ZaapiList;
import fr.quatrevieux.araknemu.network.game.out.waypoint.ZaapiUseError;
import org.checkerframework.checker.index.qual.Positive;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Dialog for traveling with a zaapi, inside a city
 * All the zaapis of the city are available, for a fixed cost
 */
public final class ZaapiDialog implements Interaction {
    private final ExplorationPlayer player;
    private final GameWaypoint zaapi;
    private final WaypointService service;
    private final ExplorationMapService mapService;

    public ZaapiDialog(ExplorationPlayer player, GameWaypoint zaapi, WaypointService service, ExplorationMapService mapService) {
        this.player = player;
        this.zaapi = zaapi;
        this.service = service;
        this.mapService = mapService;
    }

    @Override
    public ZaapiDialog start() {
        final Map<Integer, Long> destinations = new LinkedHashMap<>();
        final long cost = cost();

        for (GameWaypoint destination : service.zaapis(zaapi.areaId())) {
            if (destination.mapId() != zaapi.mapId()) {
                destinations.put(destination.mapId(), cost);
            }
        }

        player.send(new ZaapiList(zaapi.mapId(), destinations));

        return this;
    }

    @Override
    public void stop() {
        player.send(new ZaapiClosed());
    }

    /**
     * Travel to the given zaapi
     * If the zaapi is not in the same city, or if the player has not enough kamas, an error is sent and the dialog is kept open
     *
     * @param mapId The map of the target zaapi
     */
    public void travel(int mapId) {
        final GameWaypoint target = service.zaapi(mapId);
        final int cost = cost();

        if (target == null || target.areaId() != zaapi.areaId() || target.mapId() == zaapi.mapId() || player.inventory().kamas() < cost) {
            player.send(new ZaapiUseError());
            return;
        }

        final ExplorationMap map;

        try {
            map = mapService.load(target.mapId());
        } catch (EntityNotFoundException e) {
            player.send(new ZaapiUseError());
            return;
        }

        player.interactions().remove();
        stop();
        player.inventory().removeKamas(cost);

        new TeleportationTarget(map, target.cell()).apply(player);
    }

    /**
     * Cost of a travel, depending on the player and zaapi subarea alignments
     */
    private @Positive int cost() {
        final ExplorationMap map = player.map();
        final Alignment city = map == null ? Alignment.NONE : map.subArea().alignment();

        return WaypointService.zaapiCost(player.player().properties().alignment().side(), city);
    }
}
