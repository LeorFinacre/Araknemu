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

package fr.quatrevieux.araknemu.game.account.contact;

import fr.quatrevieux.araknemu.data.constant.ContactType;
import fr.quatrevieux.araknemu.data.living.entity.account.AccountContact;

/**
 * An entry of the {@link ContactList}
 */
public final class ContactEntry {
    private final AccountContact entity;
    private final String pseudo;

    /**
     * @param entity The stored contact
     * @param pseudo The account pseudo of the contact
     */
    public ContactEntry(AccountContact entity, String pseudo) {
        this.entity = entity;
        this.pseudo = pseudo;
    }

    /**
     * The account id of the contact
     */
    public int accountId() {
        return entity.contactAccountId();
    }

    /**
     * The account pseudo of the contact
     */
    public String pseudo() {
        return pseudo;
    }

    /**
     * The contact type (friend or enemy)
     */
    public ContactType type() {
        return entity.type();
    }

    /**
     * Get the stored entity
     */
    public AccountContact entity() {
        return entity;
    }
}
