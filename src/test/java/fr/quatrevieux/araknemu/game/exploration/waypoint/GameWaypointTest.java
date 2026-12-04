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

import fr.quatrevieux.araknemu.data.value.Geolocation;
import fr.quatrevieux.araknemu.data.world.entity.environment.Waypoint;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GameWaypointTest {
    @Test
    void getters() {
        GameWaypoint waypoint = new GameWaypoint(new Waypoint(10340, 123, Waypoint.Type.ZAAPI), new Geolocation(3, 6), 45);

        assertEquals(10340, waypoint.mapId());
        assertEquals(123, waypoint.cell());
        assertEquals(Waypoint.Type.ZAAPI, waypoint.type());
        assertEquals(new Geolocation(3, 6), waypoint.geolocation());
        assertEquals(45, waypoint.areaId());
    }

    @Test
    void zaapCostFrom() {
        GameWaypoint waypoint = new GameWaypoint(new Waypoint(10340, 123, Waypoint.Type.ZAAP), new Geolocation(3, 6), 45);

        assertEquals(0, waypoint.zaapCostFrom(new Geolocation(3, 6)));
        assertEquals(0, waypoint.zaapCostFrom(new Geolocation(4, 6)));
        assertEquals(10, waypoint.zaapCostFrom(new Geolocation(4, 7)));
        assertEquals(90, waypoint.zaapCostFrom(new Geolocation(-4, 3)));
        assertEquals(530, waypoint.zaapCostFrom(new Geolocation(-48, 9)));
    }
}
