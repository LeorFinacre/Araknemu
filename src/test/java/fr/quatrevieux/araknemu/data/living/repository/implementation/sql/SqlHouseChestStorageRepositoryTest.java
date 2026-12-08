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
import fr.quatrevieux.araknemu.data.living.entity.account.HouseChestStorage;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqlHouseChestStorageRepositoryTest extends GameBaseCase {
    private SqlHouseChestStorageRepository repository;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.use(HouseChestStorage.class);

        repository = new SqlHouseChestStorageRepository(new ConnectionPoolExecutor(app.database().get("game")));
    }

    @Test
    void addAndGet() {
        repository.add(new HouseChestStorage(5, 1, 1500, "1234____"));

        HouseChestStorage storage = repository.get(new HouseChestStorage(5, 1, 0, ""));

        assertEquals(5, storage.chestId());
        assertEquals(1, storage.serverId());
        assertEquals(1500, storage.kamas());
        assertEquals("1234____", storage.lockCode());
    }

    @Test
    void addShouldReplace() {
        HouseChestStorage storage = repository.add(new HouseChestStorage(5, 1, 0, ""));

        storage.setKamas(200);
        storage.setLockCode("5678____");
        repository.add(storage);

        HouseChestStorage saved = repository.get(new HouseChestStorage(5, 1, 0, ""));

        assertEquals(200, saved.kamas());
        assertEquals("5678____", saved.lockCode());
        assertEquals(1, repository.byServer(1).size());
    }

    @Test
    void getNotFound() {
        assertThrows(EntityNotFoundException.class, () -> repository.get(new HouseChestStorage(5, 1, 0, "")));
    }

    @Test
    void has() {
        repository.add(new HouseChestStorage(5, 1, 0, ""));

        assertTrue(repository.has(new HouseChestStorage(5, 1, 0, "")));
        assertFalse(repository.has(new HouseChestStorage(5, 2, 0, "")));
    }

    @Test
    void byServer() {
        repository.add(new HouseChestStorage(5, 1, 0, ""));
        repository.add(new HouseChestStorage(6, 1, 0, ""));
        repository.add(new HouseChestStorage(5, 2, 0, ""));

        assertEquals(2, repository.byServer(1).size());
        assertEquals(1, repository.byServer(2).size());
        assertEquals(0, repository.byServer(3).size());
    }

    @Test
    void delete() {
        HouseChestStorage storage = repository.add(new HouseChestStorage(5, 1, 0, ""));

        repository.delete(storage);

        assertFalse(repository.has(storage));
        assertThrows(EntityNotFoundException.class, () -> repository.delete(storage));
    }
}
