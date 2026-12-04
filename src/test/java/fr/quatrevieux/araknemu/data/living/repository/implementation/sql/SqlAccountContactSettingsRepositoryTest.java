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
import fr.quatrevieux.araknemu.data.living.entity.account.AccountContactSettings;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqlAccountContactSettingsRepositoryTest extends DatabaseTestCase {
    private SqlAccountContactSettingsRepository repository;

    @BeforeEach
    @Override
    public void setUp() throws Exception {
        super.setUp();

        repository = new SqlAccountContactSettingsRepository(new ConnectionPoolExecutor(connection));
        repository.initialize();
    }

    @AfterEach
    void tearDown() throws SQLException {
        repository.destroy();
    }

    @Test
    void getNotFound() {
        assertThrows(EntityNotFoundException.class, () -> repository.get(new AccountContactSettings(1, 2)));
    }

    @Test
    void addAndGet() {
        repository.add(new AccountContactSettings(1, 2, false));

        AccountContactSettings settings = repository.get(new AccountContactSettings(1, 2));

        assertEquals(1, settings.accountId());
        assertEquals(2, settings.serverId());
        assertFalse(settings.notifyOnConnect());
    }

    @Test
    void addShouldReplace() {
        repository.add(new AccountContactSettings(1, 2, false));
        repository.add(new AccountContactSettings(1, 2, true));

        assertTrue(repository.get(new AccountContactSettings(1, 2)).notifyOnConnect());
    }

    @Test
    void has() {
        repository.add(new AccountContactSettings(1, 2, false));

        assertTrue(repository.has(new AccountContactSettings(1, 2)));
        assertFalse(repository.has(new AccountContactSettings(1, 3)));
        assertFalse(repository.has(new AccountContactSettings(2, 2)));
    }

    @Test
    void delete() {
        repository.add(new AccountContactSettings(1, 2, false));
        repository.delete(new AccountContactSettings(1, 2));

        assertFalse(repository.has(new AccountContactSettings(1, 2)));
    }

    @Test
    void deleteNotFound() {
        assertThrows(EntityNotFoundException.class, () -> repository.delete(new AccountContactSettings(1, 2)));
    }
}
