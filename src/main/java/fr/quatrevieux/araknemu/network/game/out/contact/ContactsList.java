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
import fr.quatrevieux.araknemu.game.account.contact.ContactStatus;

import java.util.Collection;

/**
 * Send the friend list (FL) or the enemy list (iL)
 *
 * Format: [F|i]L(|[entry])*
 *
 * @see ContactFormat#entry(ContactStatus) for the entry format
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Friends.as#L112
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Enemies.as#L96
 */
public final class ContactsList {
    private final ContactType type;
    private final Collection<ContactStatus> contacts;

    public ContactsList(ContactType type, Collection<ContactStatus> contacts) {
        this.type = type;
        this.contacts = contacts;
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder(ContactFormat.prefix(type)).append('L');

        for (ContactStatus contact : contacts) {
            sb.append('|').append(ContactFormat.entry(contact));
        }

        return sb.toString();
    }
}
