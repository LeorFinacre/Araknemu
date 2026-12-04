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

package fr.quatrevieux.araknemu.game.listener.player.contact;

import fr.quatrevieux.araknemu.data.constant.ContactType;
import fr.quatrevieux.araknemu.data.living.entity.account.AccountContact;
import fr.quatrevieux.araknemu.data.living.repository.account.AccountContactRepository;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.account.contact.ContactEntry;
import fr.quatrevieux.araknemu.game.account.contact.event.ContactRemoved;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeleteContactTest extends GameBaseCase {
    private DeleteContact listener;
    private AccountContactRepository repository;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.use(AccountContact.class);

        repository = container.get(AccountContactRepository.class);
        listener = new DeleteContact(repository);
    }

    @Test
    void onContactRemoved() {
        AccountContact contact = dataSet.push(new AccountContact(1, 2, 3, ContactType.FRIEND));
        AccountContact other = dataSet.push(new AccountContact(1, 2, 4, ContactType.FRIEND));

        listener.on(new ContactRemoved(new ContactEntry(contact, "Bob")));

        assertFalse(repository.has(contact));
        assertTrue(repository.has(other));
    }

    @Test
    void onContactRemovedNotFoundShouldBeIgnored() {
        AccountContact contact = new AccountContact(1, 2, 3, ContactType.FRIEND);

        assertDoesNotThrow(() -> listener.on(new ContactRemoved(new ContactEntry(contact, "Bob"))));
    }
}
