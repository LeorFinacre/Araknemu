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

import fr.quatrevieux.araknemu.game.account.contact.ContactStatus;

/**
 * The contact has been successfully added
 *
 * Format: [F|i]AK[entry]
 *
 * @see ContactFormat#entry(ContactStatus) for the entry format
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Friends.as#L55
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Enemies.as#L39
 */
public final class AddContactSuccess {
    private final ContactStatus contact;

    public AddContactSuccess(ContactStatus contact) {
        this.contact = contact;
    }

    @Override
    public String toString() {
        return ContactFormat.prefix(contact.entry().type()) + "AK" + ContactFormat.entry(contact);
    }
}
