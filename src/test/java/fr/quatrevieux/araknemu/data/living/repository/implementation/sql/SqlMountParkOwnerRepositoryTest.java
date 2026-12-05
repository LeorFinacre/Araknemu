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
import fr.quatrevieux.araknemu.data.living.entity.guild.MountParkOwner;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqlMountParkOwnerRepositoryTest extends GameBaseCase {
    private SqlMountParkOwnerRepository repository;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.use(MountParkOwner.class);

        repository = new SqlMountParkOwnerRepository(
            new ConnectionPoolExecutor(app.database().get("game"))
        );
    }

    @Test
    void addAndGet() {
        repository.add(new MountParkOwner(10300, 1, 3, 5, 1500));

        MountParkOwner owner = repository.get(new MountParkOwner(10300, 1, 0, 0, 0));

        assertEquals(10300, owner.mapId());
        assertEquals(1, owner.serverId());
        assertEquals(3, owner.guildId());
        assertEquals(5, owner.accountId());
        assertEquals(1500, owner.salePrice());
    }

    @Test
    void addShouldReplace() {
        MountParkOwner owner = repository.add(new MountParkOwner(10300, 1, 3, 5, 0));

        owner.setSalePrice(2000);
        owner.setAccountId(6);
        repository.add(owner);

        MountParkOwner saved = repository.get(new MountParkOwner(10300, 1, 0, 0, 0));

        assertEquals(2000, saved.salePrice());
        assertEquals(6, saved.accountId());
        assertEquals(1, repository.byServer(1).size());
    }

    @Test
    void getNotFound() {
        assertThrows(EntityNotFoundException.class, () -> repository.get(new MountParkOwner(10300, 1, 0, 0, 0)));
    }

    @Test
    void has() {
        repository.add(new MountParkOwner(10300, 1, 3, 5, 0));

        assertTrue(repository.has(new MountParkOwner(10300, 1, 0, 0, 0)));
        assertFalse(repository.has(new MountParkOwner(10300, 2, 0, 0, 0)));
        assertFalse(repository.has(new MountParkOwner(10340, 1, 0, 0, 0)));
    }

    @Test
    void byServer() {
        repository.add(new MountParkOwner(10300, 1, 3, 5, 0));
        repository.add(new MountParkOwner(10340, 1, 4, 6, 0));
        repository.add(new MountParkOwner(10300, 2, 5, 7, 0));

        List<MountParkOwner> owners = new ArrayList<>(repository.byServer(1));

        assertEquals(2, owners.size());
        assertTrue(owners.stream().anyMatch(owner -> owner.mapId() == 10300 && owner.guildId() == 3));
        assertTrue(owners.stream().anyMatch(owner -> owner.mapId() == 10340 && owner.guildId() == 4));
        assertEquals(0, repository.byServer(3).size());
    }

    @Test
    void delete() {
        repository.add(new MountParkOwner(10300, 1, 3, 5, 0));
        repository.delete(new MountParkOwner(10300, 1, 3, 5, 0));

        assertFalse(repository.has(new MountParkOwner(10300, 1, 0, 0, 0)));
        assertThrows(EntityNotFoundException.class, () -> repository.delete(new MountParkOwner(10300, 1, 3, 5, 0)));
    }
}
