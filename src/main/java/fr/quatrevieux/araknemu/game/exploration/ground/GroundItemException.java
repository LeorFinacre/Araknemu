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

package fr.quatrevieux.araknemu.game.exploration.ground;

/**
 * Error raised when an item cannot be dropped on the ground
 */
public final class GroundItemException extends RuntimeException {
    private final Reason reason;

    public GroundItemException(Reason reason) {
        super("Cannot drop the item: " + reason);
        this.reason = reason;
    }

    /**
     * The error reason
     */
    public Reason reason() {
        return reason;
    }

    public static enum Reason {
        /**
         * The item cannot be dropped (not found, equipped, invalid quantity, or the player is not on a map)
         */
        NOT_DROPPABLE,

        /**
         * There is no free cell around the player
         */
        NO_FREE_CELL,
    }
}
