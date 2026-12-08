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

import org.checkerframework.checker.index.qual.NonNegative;

/**
 * Ownership of a house by an account, on a game server
 * A house without owner has no record
 */
public final class HouseOwner {
    private final int houseId;
    private final int serverId;
    private final int accountId;
    private @NonNegative long salePrice;
    private String lockCode;
    private int guildId;
    private int guildRights;

    public HouseOwner(int houseId, int serverId, int accountId, @NonNegative long salePrice, String lockCode, int guildId, int guildRights) {
        this.houseId = houseId;
        this.serverId = serverId;
        this.accountId = accountId;
        this.salePrice = salePrice;
        this.lockCode = lockCode;
        this.guildId = guildId;
        this.guildRights = guildRights;
    }

    public HouseOwner(int houseId, int serverId, int accountId, @NonNegative long salePrice, String lockCode) {
        this(houseId, serverId, accountId, salePrice, lockCode, 0, 0);
    }

    public int houseId() {
        return houseId;
    }

    public int serverId() {
        return serverId;
    }

    /**
     * The account which owns the house
     */
    public int accountId() {
        return accountId;
    }

    /**
     * The sale price of the house
     * A price of 0 means that the house is not for sale
     */
    public @NonNegative long salePrice() {
        return salePrice;
    }

    public void setSalePrice(@NonNegative long salePrice) {
        this.salePrice = salePrice;
    }

    /**
     * The code required to enter the house
     * An empty code means that the house is not locked
     */
    public String lockCode() {
        return lockCode;
    }

    public void setLockCode(String lockCode) {
        this.lockCode = lockCode;
    }

    /**
     * The guild which shares the house
     * 0 if the house is not shared
     */
    public int guildId() {
        return guildId;
    }

    /**
     * The rights given to the guild which shares the house
     * This value is a bit set of {@link fr.quatrevieux.araknemu.game.exploration.house.GuildHouseRight}
     */
    public int guildRights() {
        return guildRights;
    }

    /**
     * Share the house with a guild
     *
     * @param guildId The guild id. Use 0 to stop sharing the house.
     * @param guildRights The rights given to the guild
     */
    public void setGuild(int guildId, int guildRights) {
        this.guildId = guildId;
        this.guildRights = guildRights;
    }
}
