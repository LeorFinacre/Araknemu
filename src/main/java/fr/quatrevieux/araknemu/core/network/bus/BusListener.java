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
 * Handle the events of one bus connection
 */
public interface BusListener {
    /**
     * The connection is established
     */
    public void opened(BusLink link);

    /**
     * A message is received
     *
     * @param link The connection which receives the message
     * @param message The message, without line feed
     */
    public void received(BusLink link, String message);

    /**
     * The connection is closed
     */
    public void closed(BusLink link);
}
