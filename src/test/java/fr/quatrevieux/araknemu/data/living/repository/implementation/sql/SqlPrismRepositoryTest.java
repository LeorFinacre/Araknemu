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
import fr.quatrevieux.araknemu.data.living.entity.conquest.Prism;
import fr.quatrevieux.araknemu.data.living.transformer.InstantTransformer;
import fr.quatrevieux.araknemu.data.value.Position;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.Instant;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqlPrismRepositoryTest extends DatabaseTestCase {
    private SqlPrismRepository repository;

    @BeforeEach
    @Override
    public void setUp() throws Exception {
        super.setUp();

        repository = new SqlPrismRepository(new ConnectionPoolExecutor(connection), new InstantTransformer());
        repository.initialize();
    }

    @AfterEach
    void tearDown() throws SQLException {
        repository.destroy();
    }

    private Prism prism(int serverId, int subAreaId) {
        return new Prism(-1, serverId, Alignment.BONTARIAN, subAreaId, new Position(10540, 123), Instant.parse("2026-12-23T10:15:30Z"), 7);
    }

    @Test
    void addAndGet() {
        Prism prism = repository.add(prism(1, 454));

        assertNotEquals(-1, prism.id());

        Prism loaded = repository.get(new Prism(prism.id()));

        assertEquals(prism.id(), loaded.id());
        assertEquals(1, loaded.serverId());
        assertEquals(Alignment.BONTARIAN, loaded.alignment());
        assertEquals(454, loaded.subAreaId());
        assertEquals(new Position(10540, 123), loaded.position());
        assertEquals(Instant.parse("2026-12-23T10:15:30Z"), loaded.placedDate());
        assertEquals(7, loaded.grade());
    }

    @Test
    void getNotFound() {
        assertThrows(EntityNotFoundException.class, () -> repository.get(new Prism(404)));
    }

    @Test
    void has() {
        Prism prism = repository.add(prism(1, 454));

        assertTrue(repository.has(prism));
        assertFalse(repository.has(new Prism(404)));
    }

    @Test
    void delete() {
        Prism prism = repository.add(prism(1, 454));

        repository.delete(prism);

        assertFalse(repository.has(prism));
        assertThrows(EntityNotFoundException.class, () -> repository.delete(prism));
    }

    @Test
    void onlyOnePrismBySubAreaOnAServer() {
        repository.add(prism(1, 454));

        assertThrows(RepositoryException.class, () -> repository.add(prism(1, 454)));

        // Another server can have its own prism into the subarea
        repository.add(prism(2, 454));
    }

    @Test
    void byServer() {
        repository.add(prism(1, 454));
        repository.add(prism(1, 1));
        repository.add(prism(2, 3));

        assertEquals(
            "1,454",
            repository.byServer(1).stream().map(p -> Integer.toString(p.subAreaId())).sorted().collect(Collectors.joining(","))
        );
        assertTrue(repository.byServer(3).isEmpty());
    }
}
