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

package fr.quatrevieux.araknemu.network.game.out.info;

/**
 * Error messages related to houses and mount parks
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Infos.as#L96
 */
public final class PropertyError {
    private static final Error STORAGE_ALREADY_USED = new Error(20);
    private static final Error CANT_BUY_PUBLIC_MOUNT_PARK = new Error(96);
    private static final Error MOUNT_PARK_NOT_FOR_SALE = new Error(97);
    private static final Error ONLY_GUILD_LEADER_CAN_BUY_MOUNT_PARK = new Error(98);
    private static final Error CANT_BUY_MORE_MOUNT_PARKS = new Error(103);
    private static final Error CANT_SELL_PUBLIC_MOUNT_PARK = new Error(94);
    private static final Error CANT_SELL_NOT_OWNED_MOUNT_PARK = new Error(95);

    private PropertyError() {
        // Factory class
    }

    /**
     * The account cannot own more houses
     *
     * @param max The maximum number of houses
     */
    public static Error cantOwnMoreHouses(int max) {
        return new Error(32, max);
    }

    /**
     * The storage (i.e. house chest) is already used by another player
     */
    public static Error storageAlreadyUsed() {
        return STORAGE_ALREADY_USED;
    }

    /**
     * A public mount park cannot be bought
     */
    public static Error cantBuyPublicMountPark() {
        return CANT_BUY_PUBLIC_MOUNT_PARK;
    }

    /**
     * The mount park is not for sale
     */
    public static Error mountParkNotForSale() {
        return MOUNT_PARK_NOT_FOR_SALE;
    }

    /**
     * Only the guild leader can buy a mount park
     */
    public static Error onlyGuildLeaderCanBuyMountPark() {
        return ONLY_GUILD_LEADER_CAN_BUY_MOUNT_PARK;
    }

    /**
     * The guild cannot own more mount parks
     * A guild can own one park per 10 levels
     */
    public static Error cantBuyMoreMountParks() {
        return CANT_BUY_MORE_MOUNT_PARKS;
    }

    /**
     * A public mount park cannot be sold
     */
    public static Error cantSellPublicMountPark() {
        return CANT_SELL_PUBLIC_MOUNT_PARK;
    }

    /**
     * The mount park is not owned by the player
     */
    public static Error cantSellNotOwnedMountPark() {
        return CANT_SELL_NOT_OWNED_MOUNT_PARK;
    }
}
