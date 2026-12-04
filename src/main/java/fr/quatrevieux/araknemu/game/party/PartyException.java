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

package fr.quatrevieux.araknemu.game.party;

/**
 * Error raised when a party action cannot be performed
 */
public final class PartyException extends RuntimeException {
    private final Reason reason;

    public PartyException(Reason reason) {
        super("Party action failed: " + reason);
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
         * The player is already in a party
         */
        ALREADY_IN_PARTY,

        /**
         * The party has reached its maximum number of members
         */
        FULL,

        /**
         * The player is not a member of the party
         */
        NOT_IN_PARTY,

        /**
         * Only the party leader can perform this action
         */
        NOT_LEADER,

        /**
         * A player cannot invite or kick itself
         */
        SAME_PLAYER,
    }
}
