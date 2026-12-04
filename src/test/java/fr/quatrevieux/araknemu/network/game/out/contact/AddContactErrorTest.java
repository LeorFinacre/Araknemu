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

package fr.quatrevieux.araknemu.network.game.out.contact;

import fr.quatrevieux.araknemu.data.constant.ContactType;
import fr.quatrevieux.araknemu.game.account.contact.ContactException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AddContactErrorTest {
    @Test
    void friend() {
        assertEquals("FAEf", new AddContactError(ContactType.FRIEND, ContactException.Reason.NOT_FOUND).toString());
        assertEquals("FAEy", new AddContactError(ContactType.FRIEND, ContactException.Reason.SELF).toString());
        assertEquals("FAEa", new AddContactError(ContactType.FRIEND, ContactException.Reason.ALREADY_ADDED).toString());
        assertEquals("FAEm", new AddContactError(ContactType.FRIEND, ContactException.Reason.LIST_FULL).toString());
    }

    @Test
    void enemy() {
        assertEquals("iAEf", new AddContactError(ContactType.ENEMY, ContactException.Reason.NOT_FOUND).toString());
        assertEquals("iAEy", new AddContactError(ContactType.ENEMY, ContactException.Reason.SELF).toString());
        assertEquals("iAEa", new AddContactError(ContactType.ENEMY, ContactException.Reason.ALREADY_ADDED).toString());
        assertEquals("iAEm", new AddContactError(ContactType.ENEMY, ContactException.Reason.LIST_FULL).toString());
    }
}
