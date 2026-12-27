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
import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.living.entity.conquest.Prisoner;
import fr.quatrevieux.araknemu.data.living.transformer.InstantTransformer;
import fr.quatrevieux.araknemu.DatabaseTestCase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqlPrisonerRepositoryTest extends DatabaseTestCase {
    private SqlPrisonerRepository repository;

    @BeforeEach
    @Override
    public void setUp() throws Exception {
        super.setUp();

        repository = new SqlPrisonerRepository(new ConnectionPoolExecutor(connection), new InstantTransformer());
        repository.initialize();
    }

    @AfterEach
    void tearDown() throws SQLException {
        repository.destroy();
    }

    @Test
    void addAndGet() {
        repository.add(new Prisoner(5, Alignment.BRAKMARIAN, Instant.parse("2026-12-23T10:15:30Z")));

        Prisoner loaded = repository.get(new Prisoner(5, Alignment.NONE, Instant.EPOCH));

        assertEquals(5, loaded.playerId());
        assertEquals(Alignment.BRAKMARIAN, loaded.prison());
        assertEquals(Instant.parse("2026-12-23T10:15:30Z"), loaded.imprisonmentDate());
    }

    @Test
    void addTwiceShouldReplace() {
        repository.add(new Prisoner(5, Alignment.BRAKMARIAN, Instant.parse("2026-12-23T10:15:30Z")));
        repository.add(new Prisoner(5, Alignment.BONTARIAN, Instant.parse("2026-12-24T10:15:30Z")));

        Prisoner loaded = repository.get(new Prisoner(5, Alignment.NONE, Instant.EPOCH));

        assertEquals(Alignment.BONTARIAN, loaded.prison());
        assertEquals(Instant.parse("2026-12-24T10:15:30Z"), loaded.imprisonmentDate());
        assertEquals(1, repository.all().size());
    }

    @Test
    void getNotFound() {
        assertThrows(EntityNotFoundException.class, () -> repository.get(new Prisoner(404, Alignment.NONE, Instant.EPOCH)));
    }

    @Test
    void hasAndDelete() {
        repository.add(new Prisoner(5, Alignment.BRAKMARIAN, Instant.now()));

        assertTrue(repository.has(new Prisoner(5, Alignment.NONE, Instant.EPOCH)));
        assertFalse(repository.has(new Prisoner(6, Alignment.NONE, Instant.EPOCH)));

        repository.delete(new Prisoner(5, Alignment.NONE, Instant.EPOCH));

        assertFalse(repository.has(new Prisoner(5, Alignment.NONE, Instant.EPOCH)));
        assertThrows(EntityNotFoundException.class, () -> repository.delete(new Prisoner(5, Alignment.NONE, Instant.EPOCH)));
    }

    @Test
    void all() {
        repository.add(new Prisoner(5, Alignment.BRAKMARIAN, Instant.now()));
        repository.add(new Prisoner(6, Alignment.BONTARIAN, Instant.now()));

        assertEquals(2, repository.all().size());
    }
}
