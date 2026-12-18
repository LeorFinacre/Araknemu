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
 * Information and error messages related to the marketplaces
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Infos.as#L96
 */
public final class MarketplaceMessage {
    private static final Error BAD_ITEM = new Error(64);
    private static final Error CANNOT_PAY_TAX = new Error(65);
    private static final Error TOO_MANY_ITEMS = new Error(66);
    private static final Error NOT_ENOUGH_KAMAS = new Error(71);
    private static final Error ITEM_UNAVAILABLE = new Error(72);
    private static final Information ITEM_EXPIRED = new Information(67);
    private static final Information LOT_BOUGHT = new Information(68);

    private MarketplaceMessage() {
        // Factory class
    }

    /**
     * The item type or level is not accepted by the marketplace
     */
    public static Error badItem() {
        return BAD_ITEM;
    }

    /**
     * Not enough kamas to pay the marketplace tax
     */
    public static Error cannotPayTax() {
        return CANNOT_PAY_TAX;
    }

    /**
     * The maximum number of items on sale on the marketplace is reached
     */
    public static Error tooManyItems() {
        return TOO_MANY_ITEMS;
    }

    /**
     * Not enough kamas to buy the item
     */
    public static Error notEnoughKamas() {
        return NOT_ENOUGH_KAMAS;
    }

    /**
     * The item is no longer available at this price
     */
    public static Error itemUnavailable() {
        return ITEM_UNAVAILABLE;
    }

    /**
     * An item has been sold, and the price is credited on the bank
     *
     * @param price The price of the lot
     * @param templateId The item template id
     * @param quantity The lot size
     */
    public static Information itemSold(long price, int templateId, int quantity) {
        return new Information(65, price, templateId, templateId, quantity);
    }

    /**
     * An item has been sold while the seller was not in game
     *
     * @param price The price of the lot
     * @param templateId The item template id
     * @param quantity The lot size
     */
    public static Information itemSoldOffline(long price, int templateId, int quantity) {
        return new Information(73, price, templateId, templateId, quantity);
    }

    /**
     * An item has not been sold in time, and has been moved to the bank
     */
    public static Information itemExpired() {
        return ITEM_EXPIRED;
    }

    /**
     * A lot has been bought
     */
    public static Information lotBought() {
        return LOT_BOUGHT;
    }
}
