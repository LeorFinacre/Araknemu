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
import fr.quatrevieux.araknemu.game.conquest.ConquestService;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.Interaction;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.move.TeleportationTarget;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.exploration.waypoint.GameWaypoint;
import fr.quatrevieux.araknemu.game.exploration.waypoint.WaypointService;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import fr.quatrevieux.araknemu.network.game.out.waypoint.ZaapClosed;
import fr.quatrevieux.araknemu.network.game.out.waypoint.ZaapList;
import fr.quatrevieux.araknemu.network.game.out.waypoint.ZaapUseError;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Dialog for traveling with a zaap
 * The zaap is memorized by the player when the dialog is opened
 */
public final class ZaapDialog implements Interaction {
    private final ExplorationPlayer player;
    private final GameWaypoint zaap;
    private final WaypointService service;
    private final ExplorationMapService mapService;

    public ZaapDialog(ExplorationPlayer player, GameWaypoint zaap, WaypointService service, ExplorationMapService mapService) {
        this.player = player;
        this.zaap = zaap;
        this.service = service;
        this.mapService = mapService;
    }

    @Override
    public ZaapDialog start() {
        if (service.memorize(player.player(), zaap)) {
            player.send(Information.newZaap());
        }

        final Map<Integer, Long> destinations = new LinkedHashMap<>();

        for (GameWaypoint known : service.knownZaaps(player.player())) {
            destinations.put(known.mapId(), known.zaapCostFrom(zaap.geolocation()));
        }

        player.send(new ZaapList(player.player().savedPosition().map(), destinations));

        return this;
    }

    @Override
    public void stop() {
        player.send(new ZaapClosed());
    }

    /**
     * Travel to the given zaap
     * If the zaap is not known, or if the player has not enough kamas, an error is sent and the dialog is kept open
     *
     * @param mapId The map of the target zaap
     */
    public void travel(int mapId) {
        final GameWaypoint target = service.zaap(mapId);

        if (target == null || !service.knows(player.player(), target)) {
            player.send(new ZaapUseError());
            return;
        }

        final long cost = target.zaapCostFrom(zaap.geolocation());

        if (cost > player.inventory().kamas()) {
            player.send(new ZaapUseError());
            return;
        }

        final ExplorationMap map;

        try {
            map = mapService.load(target.mapId());
        } catch (EntityNotFoundException e) {
            player.send(new ZaapUseError());
            return;
        }

        if (isAttackedEnemyZone(map) || !map.subArea().canEnter(player.player().properties().alignment().side())) {
            player.send(new ZaapUseError());
            return;
        }

        player.interactions().remove();
        stop();

        if (cost > 0) {
            player.inventory().removeKamas(cost);
        }

        new TeleportationTarget(map, target.cell()).apply(player);
    }

    /**
     * It's not possible to use a zaap to an enemy subarea when its prism is under attack
     */
    private boolean isAttackedEnemyZone(ExplorationMap map) {
        final Alignment zoneAlignment = map.subArea().alignment();

        return map.subArea().attacked()
            && ConquestService.canConquer(zoneAlignment)
            && zoneAlignment != player.player().properties().alignment().side()
        ;
    }
}
