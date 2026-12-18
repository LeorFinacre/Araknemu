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

/**
 * The contact cannot be added
 *
 * Format: [F|i]AE[reason]
 * With reason:
 * - f : the player is not found (or not online)
 * - y : cannot add yourself
 * - a : the player is already on the list
 * - m : the list is full
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Friends.as#L55
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Enemies.as#L39
 */
public final class AddContactError {
    private final ContactType type;
    private final ContactException.Reason reason;

    public AddContactError(ContactType type, ContactException.Reason reason) {
        this.type = type;
        this.reason = reason;
    }

    @Override
    public String toString() {
        return ContactFormat.prefix(type) + "AE" + reasonCode();
    }

    private char reasonCode() {
        switch (reason) {
            case SELF:
                return 'y';

            case ALREADY_ADDED:
                return 'a';

            case LIST_FULL:
                return 'm';

            default:
                return 'f';
        }
    }
}
