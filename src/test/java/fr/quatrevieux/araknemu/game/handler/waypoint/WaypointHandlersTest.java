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

package fr.quatrevieux.araknemu.game.handler.waypoint;

import fr.quatrevieux.araknemu.data.living.entity.player.PlayerWaypoint;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.waypoint.ZaapDialog;
import fr.quatrevieux.araknemu.game.exploration.interaction.waypoint.ZaapiDialog;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.exploration.waypoint.WaypointService;
import fr.quatrevieux.araknemu.network.game.in.waypoint.LeaveZaap;
import fr.quatrevieux.araknemu.network.game.in.waypoint.LeaveZaapi;
import fr.quatrevieux.araknemu.network.game.in.waypoint.UseZaap;
import fr.quatrevieux.araknemu.network.game.in.waypoint.UseZaapi;
import fr.quatrevieux.araknemu.network.game.out.waypoint.ZaapClosed;
import fr.quatrevieux.araknemu.network.game.out.waypoint.ZaapiClosed;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WaypointHandlersTest extends GameBaseCase {
    private WaypointService service;
    private ExplorationMapService mapService;
    private ExplorationPlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushMaps().pushSubAreas().pushAreas().pushWaypoints().use(PlayerWaypoint.class);

        service = container.get(WaypointService.class);
        mapService = container.get(ExplorationMapService.class);
        player = explorationPlayer();
    }

    @Test
    void travelByZaap() throws Exception {
        service.memorize(player.player(), service.zaap(10540));
        player.interactions().start(new ZaapDialog(player, service.zaap(10300), service, mapService));

        handlePacket(new UseZaap(10540));

        assertEquals(new Position(10540, 123), player.position());
        assertFalse(player.interactions().interacting());
    }

    @Test
    void closeZaap() throws Exception {
        player.interactions().start(new ZaapDialog(player, service.zaap(10300), service, mapService));
        requestStack.clear();

        handlePacket(new LeaveZaap());

        requestStack.assertLast(new ZaapClosed());
        assertFalse(player.interactions().interacting());
    }

    @Test
    void travelByZaapi() throws Exception {
        player.interactions().start(new ZaapiDialog(player, service.zaapi(10340), service, mapService));

        handlePacket(new UseZaapi(10342));

        assertEquals(new Position(10342, 200), player.position());
        assertFalse(player.interactions().interacting());
    }

    @Test
    void closeZaapi() throws Exception {
        player.interactions().start(new ZaapiDialog(player, service.zaapi(10340), service, mapService));
        requestStack.clear();

        handlePacket(new LeaveZaapi());

        requestStack.assertLast(new ZaapiClosed());
        assertFalse(player.interactions().interacting());
    }

    @Test
    void withoutDialog() {
        assertThrows(IllegalArgumentException.class, () -> handlePacket(new UseZaap(10540)));
        assertThrows(IllegalArgumentException.class, () -> handlePacket(new LeaveZaap()));
        assertThrows(IllegalArgumentException.class, () -> handlePacket(new UseZaapi(10342)));
        assertThrows(IllegalArgumentException.class, () -> handlePacket(new LeaveZaapi()));
    }

    @Test
    void wrongDialog() {
        player.interactions().start(new ZaapiDialog(player, service.zaapi(10340), service, mapService));

        assertThrows(IllegalArgumentException.class, () -> handlePacket(new UseZaap(10540)));
        assertThrows(IllegalArgumentException.class, () -> handlePacket(new LeaveZaap()));
    }
}
