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

package fr.quatrevieux.araknemu.data.living.repository.implementation.sql;

import fr.quatrevieux.araknemu.core.dbal.executor.ConnectionPoolExecutor;
import fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException;
import fr.quatrevieux.araknemu.data.living.entity.player.Player;
import fr.quatrevieux.araknemu.data.living.entity.player.PlayerWaypoint;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqlPlayerWaypointRepositoryTest extends GameBaseCase {
    private SqlPlayerWaypointRepository repository;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.use(PlayerWaypoint.class);

        repository = new SqlPlayerWaypointRepository(
            new ConnectionPoolExecutor(app.database().get("game"))
        );
    }

    @Test
    void addAndGet() {
        repository.add(new PlayerWaypoint(1, 10300));

        PlayerWaypoint waypoint = repository.get(new PlayerWaypoint(1, 10300));

        assertEquals(1, waypoint.playerId());
        assertEquals(10300, waypoint.mapId());
    }

    @Test
    void addTwiceShouldNotFail() {
        repository.add(new PlayerWaypoint(1, 10300));
        repository.add(new PlayerWaypoint(1, 10300));

        assertEquals(1, repository.byPlayer(new Player(1)).size());
    }

    @Test
    void getNotFound() {
        assertThrows(EntityNotFoundException.class, () -> repository.get(new PlayerWaypoint(1, 10300)));
    }

    @Test
    void has() {
        repository.add(new PlayerWaypoint(1, 10300));

        assertTrue(repository.has(new PlayerWaypoint(1, 10300)));
        assertFalse(repository.has(new PlayerWaypoint(2, 10300)));
        assertFalse(repository.has(new PlayerWaypoint(1, 10340)));
    }

    @Test
    void byPlayer() {
        repository.add(new PlayerWaypoint(1, 10300));
        repository.add(new PlayerWaypoint(1, 10340));
        repository.add(new PlayerWaypoint(2, 10540));

        List<PlayerWaypoint> waypoints = new ArrayList<>(repository.byPlayer(new Player(1)));

        assertEquals(2, waypoints.size());
        assertTrue(waypoints.stream().anyMatch(waypoint -> waypoint.mapId() == 10300));
        assertTrue(waypoints.stream().anyMatch(waypoint -> waypoint.mapId() == 10340));
        assertEquals(0, repository.byPlayer(new Player(3)).size());
    }

    @Test
    void delete() {
        repository.add(new PlayerWaypoint(1, 10300));
        repository.delete(new PlayerWaypoint(1, 10300));

        assertFalse(repository.has(new PlayerWaypoint(1, 10300)));
        assertThrows(EntityNotFoundException.class, () -> repository.delete(new PlayerWaypoint(1, 10300)));
    }
}
