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

package fr.quatrevieux.araknemu.game.account.contact.event;

import fr.quatrevieux.araknemu.game.account.contact.ContactEntry;

/**
 * Event triggered when a contact (friend or enemy) is removed from the contact list
 */
public final class ContactRemoved {
    private final ContactEntry entry;

    public ContactRemoved(ContactEntry entry) {
        this.entry = entry;
    }

    public ContactEntry entry() {
        return entry;
    }
}
