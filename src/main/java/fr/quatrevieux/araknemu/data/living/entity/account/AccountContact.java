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

package fr.quatrevieux.araknemu.data.living.entity.account;

import fr.quatrevieux.araknemu.data.constant.ContactType;

/**
 * A contact (friend or enemy) of an account, for a given game server
 *
 * Contacts are linked to accounts and not characters, like on the official server
 * The primary key is (accountId, serverId, contactAccountId), so an account can only be either a friend or an enemy
 */
public final class AccountContact {
    private final int accountId;
    private final int serverId;
    private final int contactAccountId;
    private final ContactType type;

    public AccountContact(int accountId, int serverId, int contactAccountId, ContactType type) {
        this.accountId = accountId;
        this.serverId = serverId;
        this.contactAccountId = contactAccountId;
        this.type = type;
    }

    /**
     * The owner account id of the contact list
     */
    public int accountId() {
        return accountId;
    }

    /**
     * The game server id
     */
    public int serverId() {
        return serverId;
    }

    /**
     * The account id of the contact
     */
    public int contactAccountId() {
        return contactAccountId;
    }

    /**
     * The contact type (friend or enemy)
     */
    public ContactType type() {
        return type;
    }
}
