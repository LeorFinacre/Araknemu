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

package fr.quatrevieux.araknemu.core.network.bus;

/**
 * A connection of the bus between the authentication server and the game servers
 *
 * The messages are text lines, without the line feed
 */
public interface BusLink {
    /**
     * Send a message to the other side
     *
     * @param message The message, without line feed
     */
    public void send(String message);

    /**
     * Close the connection
     */
    public void close();

    /**
     * Check if the connection is still open
     */
    public boolean isOpen();
}
