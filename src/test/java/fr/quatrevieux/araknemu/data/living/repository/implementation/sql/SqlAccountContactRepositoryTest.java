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
import fr.quatrevieux.araknemu.data.constant.ContactType;
import fr.quatrevieux.araknemu.data.living.entity.account.AccountContact;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.Collection;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqlAccountContactRepositoryTest extends DatabaseTestCase {
    private SqlAccountContactRepository repository;

    @BeforeEach
    @Override
    public void setUp() throws Exception {
        super.setUp();

        repository = new SqlAccountContactRepository(new ConnectionPoolExecutor(connection));
        repository.initialize();
    }

    @AfterEach
    void tearDown() throws SQLException {
        repository.destroy();
    }

    @Test
    void getNotFound() {
        assertThrows(EntityNotFoundException.class, () -> repository.get(new AccountContact(1, 2, 3, ContactType.FRIEND)));
    }

    @Test
    void addAndGet() {
        repository.add(new AccountContact(1, 2, 3, ContactType.ENEMY));

        AccountContact contact = repository.get(new AccountContact(1, 2, 3, ContactType.FRIEND));

        assertEquals(1, contact.accountId());
        assertEquals(2, contact.serverId());
        assertEquals(3, contact.contactAccountId());
        assertEquals(ContactType.ENEMY, contact.type());
    }

    @Test
    void addShouldReplaceType() {
        repository.add(new AccountContact(1, 2, 3, ContactType.FRIEND));
        repository.add(new AccountContact(1, 2, 3, ContactType.ENEMY));

        assertEquals(ContactType.ENEMY, repository.get(new AccountContact(1, 2, 3, ContactType.FRIEND)).type());
        assertEquals(1, repository.byAccount(1, 2).size());
    }

    @Test
    void has() {
        repository.add(new AccountContact(1, 2, 3, ContactType.FRIEND));

        assertTrue(repository.has(new AccountContact(1, 2, 3, ContactType.FRIEND)));
        assertTrue(repository.has(new AccountContact(1, 2, 3, ContactType.ENEMY)));
        assertFalse(repository.has(new AccountContact(1, 1, 3, ContactType.FRIEND)));
        assertFalse(repository.has(new AccountContact(1, 2, 4, ContactType.FRIEND)));
        assertFalse(repository.has(new AccountContact(3, 2, 1, ContactType.FRIEND)));
    }

    @Test
    void delete() {
        repository.add(new AccountContact(1, 2, 3, ContactType.FRIEND));
        repository.delete(new AccountContact(1, 2, 3, ContactType.FRIEND));

        assertFalse(repository.has(new AccountContact(1, 2, 3, ContactType.FRIEND)));
    }

    @Test
    void deleteNotFound() {
        assertThrows(EntityNotFoundException.class, () -> repository.delete(new AccountContact(1, 2, 3, ContactType.FRIEND)));
    }

    @Test
    void byAccount() {
        repository.add(new AccountContact(1, 2, 3, ContactType.FRIEND));
        repository.add(new AccountContact(1, 2, 4, ContactType.ENEMY));
        repository.add(new AccountContact(1, 2, 5, ContactType.FRIEND));
        repository.add(new AccountContact(1, 3, 6, ContactType.FRIEND)); // Other server
        repository.add(new AccountContact(7, 2, 1, ContactType.FRIEND)); // Other account

        Collection<AccountContact> contacts = repository.byAccount(1, 2);

        assertEquals(3, contacts.size());
        assertEquals(
            "3:FRIEND,4:ENEMY,5:FRIEND",
            contacts.stream()
                .sorted((a, b) -> Integer.compare(a.contactAccountId(), b.contactAccountId()))
                .map(c -> c.contactAccountId() + ":" + c.type())
                .collect(Collectors.joining(","))
        );

        assertTrue(repository.byAccount(2, 2).isEmpty());
    }
}
