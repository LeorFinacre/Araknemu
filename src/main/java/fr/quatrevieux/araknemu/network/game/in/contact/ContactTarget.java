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

package fr.quatrevieux.araknemu.network.game.in.contact;

import fr.quatrevieux.araknemu.core.network.parser.ParsePacketException;

/**
 * Target of a contact add or remove request
 *
 * The client sends the name with a prefix:
 * - "*" for an account pseudo (used by the friends UI list items)
 * - "%" for a character name (used by the friends UI input)
 * - no prefix for a character name (used by the context menu and chat commands)
 */
public final class ContactTarget {
    private final String name;
    private final boolean account;

    /**
     * @param name The name, without prefix
     * @param account true if the name is an account pseudo, false for a character name
     */
    public ContactTarget(String name, boolean account) {
        this.name = name;
        this.account = account;
    }

    /**
     * The account pseudo or character name, without prefix
     */
    public String name() {
        return name;
    }

    /**
     * Is the name an account pseudo ?
     * If false, the name is a character name
     */
    public boolean account() {
        return account;
    }

    /**
     * Parse the target from the packet data
     *
     * @param packet The full packet, used for error message
     * @param input The packet data
     *
     * @throws ParsePacketException When the name is empty
     */
    public static ContactTarget parse(String packet, String input) throws ParsePacketException {
        boolean account = false;
        String name = input;

        if (!input.isEmpty() && (input.charAt(0) == '*' || input.charAt(0) == '%')) {
            account = input.charAt(0) == '*';
            name = input.substring(1);
        }

        if (name.isEmpty()) {
            throw new ParsePacketException(packet, "The contact name must not be empty");
        }

        return new ContactTarget(name, account);
    }
}
