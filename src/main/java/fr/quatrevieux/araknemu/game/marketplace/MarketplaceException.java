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

package fr.quatrevieux.araknemu.game.marketplace;

/**
 * An action on a marketplace has failed
 */
public final class MarketplaceException extends RuntimeException {
    private final Reason reason;

    public MarketplaceException(Reason reason) {
        super("Marketplace action failed : " + reason);
        this.reason = reason;
    }

    public Reason reason() {
        return reason;
    }

    public static enum Reason {
        /**
         * Invalid item, quantity or price : the action is ignored
         */
        INVALID,

        /**
         * The item type or level is not accepted by the marketplace
         */
        BAD_ITEM,

        /**
         * The account has reached the maximum number of items on sale on the marketplace
         */
        TOO_MANY_ITEMS,

        /**
         * The seller cannot pay the tax
         */
        CANNOT_PAY_TAX,

        /**
         * The buyer has not enough kamas
         */
        NOT_ENOUGH_KAMAS,

        /**
         * The item is no longer available at the given price
         */
        UNAVAILABLE,
    }
}
