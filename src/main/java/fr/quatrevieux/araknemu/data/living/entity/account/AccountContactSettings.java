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

/**
 * Contact list settings of an account, for a given game server
 */
public final class AccountContactSettings {
    private final int accountId;
    private final int serverId;
    private final boolean notifyOnConnect;

    /**
     * @param accountId The owner account id
     * @param serverId The game server id
     * @param notifyOnConnect Does the account should be notified when a friend connects ?
     */
    public AccountContactSettings(int accountId, int serverId, boolean notifyOnConnect) {
        this.accountId = accountId;
        this.serverId = serverId;
        this.notifyOnConnect = notifyOnConnect;
    }

    /**
     * Create the entity used as primary key for repository operations
     *
     * @param accountId The owner account id
     * @param serverId The game server id
     */
    public AccountContactSettings(int accountId, int serverId) {
        this(accountId, serverId, true);
    }

    /**
     * The owner account id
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
     * Does the account should be notified when a friend connects ?
     */
    public boolean notifyOnConnect() {
        return notifyOnConnect;
    }
}
