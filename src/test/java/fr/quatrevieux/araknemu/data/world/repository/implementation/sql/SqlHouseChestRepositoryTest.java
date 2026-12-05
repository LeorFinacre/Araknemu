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
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.data.world.entity.environment.HouseChest;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqlHouseChestRepositoryTest extends GameBaseCase {
    private SqlHouseChestRepository repository;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushHouseChests();

        repository = new SqlHouseChestRepository(new ConnectionPoolExecutor(app.database().get("game")));
    }

    @Test
    void get() {
        HouseChest chest = repository.get(new HouseChest(2, 0, new Position(0, 0)));

        assertEquals(2, chest.id());
        assertEquals(66, chest.houseId());
        assertEquals(new Position(10340, 160), chest.position());
    }

    @Test
    void getNotFound() {
        assertThrows(EntityNotFoundException.class, () -> repository.get(new HouseChest(404, 0, new Position(0, 0))));
    }

    @Test
    void has() {
        assertTrue(repository.has(new HouseChest(1, 0, new Position(0, 0))));
        assertFalse(repository.has(new HouseChest(404, 0, new Position(0, 0))));
    }

    @Test
    void all() {
        List<HouseChest> chests = new ArrayList<>(repository.all());

        assertEquals(3, chests.size());
        assertEquals(67, chests.get(2).houseId());
        assertEquals(new Position(10342, 150), chests.get(2).position());
    }
}
