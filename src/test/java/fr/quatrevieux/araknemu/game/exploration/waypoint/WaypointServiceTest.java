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

import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.living.entity.player.PlayerWaypoint;
import fr.quatrevieux.araknemu.data.living.repository.player.PlayerWaypointRepository;
import fr.quatrevieux.araknemu.data.world.entity.environment.Waypoint;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collection;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class WaypointServiceTest extends GameBaseCase {
    private WaypointService service;
    private GamePlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushMaps().pushSubAreas().pushAreas().pushWaypoints().use(PlayerWaypoint.class);
        dataSet.pushWaypoint(new Waypoint(404, 0, Waypoint.Type.ZAAP)); // Map not found : ignored

        service = container.get(WaypointService.class);
        player = gamePlayer(true);
    }

    @Test
    void preload() {
        Logger logger = mock(Logger.class);

        service.preload(logger);

        verify(logger).info("Loading waypoints...");
        verify(logger).info("{} zaaps and {} zaapis loaded", 3, 2);
        assertEquals("map.waypoint", service.name());
    }

    @Test
    void zaap() {
        GameWaypoint zaap = service.zaap(10300);

        assertEquals(10300, zaap.mapId());
        assertEquals(279, zaap.cell());
        assertEquals(Waypoint.Type.ZAAP, zaap.type());
        assertEquals(-4, zaap.geolocation().x());
        assertEquals(3, zaap.geolocation().y());
        assertEquals(45, zaap.areaId());

        assertNull(service.zaap(10342));
        assertNull(service.zaap(404));
    }

    @Test
    void zaapi() {
        assertEquals(Waypoint.Type.ZAAPI, service.zaapi(10340).type());
        assertEquals(Waypoint.Type.ZAAP, service.zaap(10340).type());
        assertEquals(200, service.zaapi(10342).cell());
        assertNull(service.zaapi(10300));
    }

    @Test
    void zaapisByArea() {
        assertEquals(2, service.zaapis(45).size());
        assertEquals(0, service.zaapis(46).size());
    }

    @Test
    void memorizeAndKnownZaaps() {
        assertTrue(service.knownZaaps(player).isEmpty());
        assertFalse(service.knows(player, service.zaap(10300)));

        assertTrue(service.memorize(player, service.zaap(10300)));
        assertFalse(service.memorize(player, service.zaap(10300)));
        assertTrue(service.memorize(player, service.zaap(10540)));

        assertTrue(service.knows(player, service.zaap(10300)));
        assertFalse(service.knows(player, service.zaap(10340)));
        assertTrue(container.get(PlayerWaypointRepository.class).has(new PlayerWaypoint(player.id(), 10300)));

        Collection<Integer> known = service.knownZaaps(player).stream().map(GameWaypoint::mapId).collect(Collectors.toList());

        assertEquals(2, known.size());
        assertTrue(known.contains(10300));
        assertTrue(known.contains(10540));
    }

    @Test
    void knownZaapsShouldIgnoreRemovedZaaps() {
        container.get(PlayerWaypointRepository.class).add(new PlayerWaypoint(player.id(), 10342));

        assertTrue(service.knownZaaps(player).isEmpty());
    }

    @Test
    void allZaapsKnown() {
        setConfigValue("player.allZaapsKnown", "true");

        assertEquals(3, service.knownZaaps(player).size());
        assertTrue(service.knows(player, service.zaap(10340)));
        assertFalse(service.memorize(player, service.zaap(10340)));
        assertFalse(container.get(PlayerWaypointRepository.class).has(new PlayerWaypoint(player.id(), 10340)));
    }

    @Test
    void zaapiCost() {
        assertEquals(10, WaypointService.zaapiCost(Alignment.BONTARIAN, Alignment.BONTARIAN));
        assertEquals(10, WaypointService.zaapiCost(Alignment.BRAKMARIAN, Alignment.BRAKMARIAN));
        assertEquals(20, WaypointService.zaapiCost(Alignment.NEUTRAL, Alignment.BONTARIAN));
        assertEquals(20, WaypointService.zaapiCost(Alignment.MERCENARY, Alignment.BRAKMARIAN));
        assertEquals(20, WaypointService.zaapiCost(Alignment.NEUTRAL, Alignment.NONE));
        assertEquals(20, WaypointService.zaapiCost(Alignment.NEUTRAL, Alignment.NEUTRAL));
    }

    @Test
    void canUseZaapi() {
        assertTrue(WaypointService.canUseZaapi(Alignment.BONTARIAN, Alignment.BONTARIAN));
        assertTrue(WaypointService.canUseZaapi(Alignment.NEUTRAL, Alignment.BONTARIAN));
        assertTrue(WaypointService.canUseZaapi(Alignment.MERCENARY, Alignment.BRAKMARIAN));
        assertTrue(WaypointService.canUseZaapi(Alignment.BRAKMARIAN, Alignment.NONE));
        assertFalse(WaypointService.canUseZaapi(Alignment.BRAKMARIAN, Alignment.BONTARIAN));
        assertFalse(WaypointService.canUseZaapi(Alignment.BONTARIAN, Alignment.BRAKMARIAN));
    }
}
