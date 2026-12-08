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

package fr.quatrevieux.araknemu.data.living.entity.guild;

import org.checkerframework.checker.index.qual.NonNegative;

/**
 * Ownership of a mount park by a guild, on a game server
 * A mount park without owner has no record
 */
public final class MountParkOwner {
    private final int mapId;
    private final int serverId;
    private final int guildId;
    private int accountId;
    private @NonNegative long salePrice;

    public MountParkOwner(int mapId, int serverId, int guildId, int accountId, @NonNegative long salePrice) {
        this.mapId = mapId;
        this.serverId = serverId;
        this.guildId = guildId;
        this.accountId = accountId;
        this.salePrice = salePrice;
    }

    /**
     * The map of the mount park
     */
    public int mapId() {
        return mapId;
    }

    public int serverId() {
        return serverId;
    }

    /**
     * The guild which owns the mount park
     */
    public int guildId() {
        return guildId;
    }

    /**
     * The account of the guild member who bought the park or put it on sale
     * This account receives the kamas when the park is sold
     */
    public int accountId() {
        return accountId;
    }

    public void setAccountId(int accountId) {
        this.accountId = accountId;
    }

    /**
     * The sale price of the park
     * A price of 0 means that the park is not for sale
     */
    public @NonNegative long salePrice() {
        return salePrice;
    }

    public void setSalePrice(@NonNegative long salePrice) {
        this.salePrice = salePrice;
    }
}
