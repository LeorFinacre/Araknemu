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
import fr.quatrevieux.araknemu.core.dbal.repository.RepositoryException;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.data.world.entity.environment.House;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqlHouseRepositoryTest extends GameBaseCase {
    private SqlHouseRepository repository;
    private ConnectionPoolExecutor executor;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        executor = new ConnectionPoolExecutor(app.database().get("game"));
        repository = new SqlHouseRepository(executor);

        dataSet.pushHouses();
    }

    @Test
    void getNotFound() {
        assertThrows(EntityNotFoundException.class, () -> repository.get(new House(404, new Position[0], new Position(0, 0), 0)));
    }

    @Test
    void getFound() {
        House house = repository.get(new House(67, new Position[0], new Position(0, 0), 0));

        assertEquals(67, house.id());
        assertArrayEquals(new Position[] {new Position(10300, 225), new Position(10540, 100)}, house.doors());
        assertEquals(new Position(10342, 200), house.entrance());
        assertEquals(2000, house.price());
    }

    @Test
    void has() {
        assertTrue(repository.has(new House(66, new Position[0], new Position(0, 0), 0)));
        assertFalse(repository.has(new House(404, new Position[0], new Position(0, 0), 0)));
    }

    @Test
    void all() {
        List<House> houses = new ArrayList<>(repository.all());

        assertEquals(3, houses.size());
        assertEquals(66, houses.get(0).id());
        assertArrayEquals(new Position[] {new Position(10300, 194)}, houses.get(0).doors());
        assertEquals(67, houses.get(1).id());
        assertEquals(68, houses.get(2).id());
    }

    @Test
    void invalidDoors() throws Exception {
        executor.query("INSERT INTO HOUSE (HOUSE_ID, DOORS, ENTRANCE_MAP_ID, ENTRANCE_CELL_ID, PRICE) VALUES (100, '10300;194', 10340, 200, 1000)");

        assertThrows(RepositoryException.class, () -> repository.get(new House(100, new Position[0], new Position(0, 0), 0)));
    }
}
