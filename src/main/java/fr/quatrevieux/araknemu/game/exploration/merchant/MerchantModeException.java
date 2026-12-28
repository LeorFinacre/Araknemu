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

package fr.quatrevieux.araknemu.game.exploration.merchant;

/**
 * The merchant mode cannot be started
 */
public final class MerchantModeException extends RuntimeException {
    private final Reason reason;

    public MerchantModeException(Reason reason) {
        super("Cannot start the merchant mode: " + reason);

        this.reason = reason;
    }

    /**
     * Why the merchant mode cannot be started
     */
    public Reason reason() {
        return reason;
    }

    public enum Reason {
        /**
         * The player is not allowed to be a merchant here
         */
        NOT_ALLOWED,

        /**
         * The store has no items
         */
        EMPTY_STORE,

        /**
         * The maximum number of merchants on the map is reached
         */
        TOO_MANY_MERCHANTS,

        /**
         * The player cannot pay the tax
         */
        NOT_ENOUGH_KAMAS,

        /**
         * The dishonor points of the player forbid the merchant mode ("Vous faites fuir vos clients en mode marchand")
         */
        DISHONORED,
    }
}
