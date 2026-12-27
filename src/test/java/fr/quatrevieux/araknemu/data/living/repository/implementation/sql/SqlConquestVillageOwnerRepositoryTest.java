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

import fr.quatrevieux.araknemu.DatabaseTestCase;
import fr.quatrevieux.araknemu.core.dbal.executor.ConnectionPoolExecutor;
import fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException;
import fr.quatrevieux.araknemu.core.dbal.repository.RepositoryException;
import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.living.entity.conquest.ConquestVillageOwner;
import fr.quatrevieux.araknemu.data.living.transformer.InstantTransformer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.Instant;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqlConquestVillageOwnerRepositoryTest extends DatabaseTestCase {
    private SqlConquestVillageOwnerRepository repository;

    @BeforeEach
    @Override
    public void setUp() throws Exception {
        super.setUp();

        repository = new SqlConquestVillageOwnerRepository(new ConnectionPoolExecutor(connection), new InstantTransformer());
        repository.initialize();
    }

    @AfterEach
    void tearDown() throws SQLException {
        repository.destroy();
    }

    @Test
    void addAndGet() {
        repository.add(new ConquestVillageOwner(1, 120, Alignment.BONTARIAN, Instant.parse("2026-12-23T10:15:30Z")));

        ConquestVillageOwner loaded = repository.get(new ConquestVillageOwner(1, 120, Alignment.NONE, Instant.EPOCH));

        assertEquals(1, loaded.serverId());
        assertEquals(120, loaded.villageId());
        assertEquals(Alignment.BONTARIAN, loaded.alignment());
        assertEquals(Instant.parse("2026-12-23T10:15:30Z"), loaded.captureDate());
    }

    @Test
    void addTwiceShouldFail() {
        repository.add(new ConquestVillageOwner(1, 120, Alignment.BONTARIAN, Instant.now()));

        assertThrows(RepositoryException.class, () -> repository.add(new ConquestVillageOwner(1, 120, Alignment.BRAKMARIAN, Instant.now())));
    }

    @Test
    void getNotFound() {
        assertThrows(EntityNotFoundException.class, () -> repository.get(new ConquestVillageOwner(1, 404, Alignment.NONE, Instant.EPOCH)));
    }

    @Test
    void has() {
        repository.add(new ConquestVillageOwner(1, 120, Alignment.BONTARIAN, Instant.now()));

        assertTrue(repository.has(new ConquestVillageOwner(1, 120, Alignment.NONE, Instant.EPOCH)));
        assertFalse(repository.has(new ConquestVillageOwner(2, 120, Alignment.NONE, Instant.EPOCH)));
        assertFalse(repository.has(new ConquestVillageOwner(1, 121, Alignment.NONE, Instant.EPOCH)));
    }

    @Test
    void delete() {
        repository.add(new ConquestVillageOwner(1, 120, Alignment.BONTARIAN, Instant.now()));
        repository.delete(new ConquestVillageOwner(1, 120, Alignment.NONE, Instant.EPOCH));

        assertFalse(repository.has(new ConquestVillageOwner(1, 120, Alignment.NONE, Instant.EPOCH)));
        assertThrows(EntityNotFoundException.class, () -> repository.delete(new ConquestVillageOwner(1, 120, Alignment.NONE, Instant.EPOCH)));
    }

    @Test
    void save() {
        repository.add(new ConquestVillageOwner(1, 120, Alignment.BONTARIAN, Instant.now()));
        repository.save(new ConquestVillageOwner(1, 120, Alignment.NEUTRAL, Instant.parse("2026-12-24T08:00:00Z")));

        ConquestVillageOwner loaded = repository.get(new ConquestVillageOwner(1, 120, Alignment.NONE, Instant.EPOCH));

        assertEquals(Alignment.NEUTRAL, loaded.alignment());
        assertEquals(Instant.parse("2026-12-24T08:00:00Z"), loaded.captureDate());
        assertThrows(EntityNotFoundException.class, () -> repository.save(new ConquestVillageOwner(2, 120, Alignment.NEUTRAL, Instant.now())));
    }

    @Test
    void byServer() {
        repository.add(new ConquestVillageOwner(1, 120, Alignment.BONTARIAN, Instant.now()));
        repository.add(new ConquestVillageOwner(1, 121, Alignment.BRAKMARIAN, Instant.now()));
        repository.add(new ConquestVillageOwner(2, 120, Alignment.NEUTRAL, Instant.now()));

        assertEquals("120,121", repository.byServer(1).stream().map(owner -> Integer.toString(owner.villageId())).sorted().collect(Collectors.joining(",")));
        assertEquals(Alignment.NEUTRAL, repository.byServer(2).iterator().next().alignment());
        assertTrue(repository.byServer(3).isEmpty());
    }
}
