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

package fr.quatrevieux.araknemu.game.account.contact;

/**
 * Error raised when an operation on the {@link ContactList} cannot be performed
 */
public final class ContactException extends Exception {
    private final Reason reason;

    public ContactException(Reason reason) {
        super("Contact operation failed: " + reason);

        this.reason = reason;
    }

    /**
     * Get the error reason
     */
    public Reason reason() {
        return reason;
    }

    public enum Reason {
        /**
         * The requested contact cannot be found (not online when adding, or not in the list when removing)
         */
        NOT_FOUND,

        /**
         * The account tries to add itself
         */
        SELF,

        /**
         * The contact is already present on the list (as friend or as enemy)
         */
        ALREADY_ADDED,

        /**
         * The maximum number of contacts is reached
         */
        LIST_FULL,
    }
}
