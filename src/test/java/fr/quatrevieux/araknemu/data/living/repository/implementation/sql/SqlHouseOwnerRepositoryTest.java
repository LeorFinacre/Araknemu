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
import fr.quatrevieux.araknemu.data.living.entity.account.HouseOwner;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqlHouseOwnerRepositoryTest extends GameBaseCase {
    private SqlHouseOwnerRepository repository;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.use(HouseOwner.class);

        repository = new SqlHouseOwnerRepository(
            new ConnectionPoolExecutor(app.database().get("game"))
        );
    }

    @Test
    void addAndGet() {
        repository.add(new HouseOwner(66, 1, 5, 1500, "1234____"));

        HouseOwner owner = repository.get(new HouseOwner(66, 1, 0, 0, ""));

        assertEquals(66, owner.houseId());
        assertEquals(1, owner.serverId());
        assertEquals(5, owner.accountId());
        assertEquals(1500, owner.salePrice());
        assertEquals("1234____", owner.lockCode());
    }

    @Test
    void addShouldReplace() {
        HouseOwner owner = repository.add(new HouseOwner(66, 1, 5, 0, ""));

        owner.setSalePrice(2000);
        owner.setLockCode("5678____");
        repository.add(owner);

        HouseOwner saved = repository.get(new HouseOwner(66, 1, 0, 0, ""));

        assertEquals(2000, saved.salePrice());
        assertEquals("5678____", saved.lockCode());
        assertEquals(1, repository.byServer(1).size());
    }

    @Test
    void getNotFound() {
        assertThrows(EntityNotFoundException.class, () -> repository.get(new HouseOwner(66, 1, 0, 0, "")));
    }

    @Test
    void has() {
        repository.add(new HouseOwner(66, 1, 5, 0, ""));

        assertTrue(repository.has(new HouseOwner(66, 1, 0, 0, "")));
        assertFalse(repository.has(new HouseOwner(66, 2, 0, 0, "")));
        assertFalse(repository.has(new HouseOwner(67, 1, 0, 0, "")));
    }

    @Test
    void byServer() {
        repository.add(new HouseOwner(66, 1, 5, 0, ""));
        repository.add(new HouseOwner(67, 1, 6, 0, ""));
        repository.add(new HouseOwner(66, 2, 7, 0, ""));

        List<HouseOwner> owners = new ArrayList<>(repository.byServer(1));

        assertEquals(2, owners.size());
        assertTrue(owners.stream().anyMatch(owner -> owner.houseId() == 66 && owner.accountId() == 5));
        assertTrue(owners.stream().anyMatch(owner -> owner.houseId() == 67 && owner.accountId() == 6));
        assertEquals(0, repository.byServer(3).size());
    }

    @Test
    void delete() {
        repository.add(new HouseOwner(66, 1, 5, 0, ""));
        repository.delete(new HouseOwner(66, 1, 5, 0, ""));

        assertFalse(repository.has(new HouseOwner(66, 1, 0, 0, "")));
        assertThrows(EntityNotFoundException.class, () -> repository.delete(new HouseOwner(66, 1, 5, 0, "")));
    }
}
