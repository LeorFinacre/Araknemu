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

package fr.quatrevieux.araknemu.data.world.repository.implementation.sql;

import fr.quatrevieux.araknemu.core.dbal.executor.ConnectionPoolExecutor;
import fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException;
import fr.quatrevieux.araknemu.data.world.entity.environment.Waypoint;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqlWaypointRepositoryTest extends GameBaseCase {
    private SqlWaypointRepository repository;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        repository = new SqlWaypointRepository(
            new ConnectionPoolExecutor(app.database().get("game"))
        );

        dataSet.pushWaypoints();
    }

    @Test
    void getNotFound() {
        assertThrows(EntityNotFoundException.class, () -> repository.get(new Waypoint(404, 0, Waypoint.Type.ZAAP)));
        assertThrows(EntityNotFoundException.class, () -> repository.get(new Waypoint(10300, 0, Waypoint.Type.ZAAPI)));
    }

    @Test
    void getFound() {
        Waypoint zaap = repository.get(new Waypoint(10340, 0, Waypoint.Type.ZAAP));
        Waypoint zaapi = repository.get(new Waypoint(10342, 0, Waypoint.Type.ZAAPI));

        assertEquals(10340, zaap.mapId());
        assertEquals(123, zaap.cellId());
        assertEquals(Waypoint.Type.ZAAP, zaap.type());
        assertEquals(10342, zaapi.mapId());
        assertEquals(200, zaapi.cellId());
        assertEquals(Waypoint.Type.ZAAPI, zaapi.type());
    }

    @Test
    void has() {
        assertTrue(repository.has(new Waypoint(10340, 0, Waypoint.Type.ZAAP)));
        assertTrue(repository.has(new Waypoint(10340, 0, Waypoint.Type.ZAAPI)));
        assertFalse(repository.has(new Waypoint(10342, 0, Waypoint.Type.ZAAP)));
        assertFalse(repository.has(new Waypoint(404, 0, Waypoint.Type.ZAAPI)));
    }

    @Test
    void all() {
        List<Waypoint> waypoints = new ArrayList<>(repository.all());

        assertEquals(5, waypoints.size());
        assertEquals(3, waypoints.stream().filter(waypoint -> waypoint.type() == Waypoint.Type.ZAAP).count());
        assertEquals(2, waypoints.stream().filter(waypoint -> waypoint.type() == Waypoint.Type.ZAAPI).count());
    }
}
