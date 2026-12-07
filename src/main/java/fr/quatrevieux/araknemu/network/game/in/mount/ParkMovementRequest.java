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

package fr.quatrevieux.araknemu.network.game.in.mount;

import fr.quatrevieux.araknemu.core.network.parser.Packet;
import fr.quatrevieux.araknemu.core.network.parser.ParsePacketException;
import fr.quatrevieux.araknemu.core.network.parser.SinglePacketParser;
import org.checkerframework.common.value.qual.MinLen;

/**
 * Move a mount between the shed and the park, or free a mount of the park
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Exchange.as#L126
 */
public final class ParkMovementRequest implements Packet {
    private final char action;
    private final int id;

    public ParkMovementRequest(char action, int id) {
        this.action = action;
        this.id = id;
    }

    public char action() {
        return action;
    }

    public int id() {
        return id;
    }

    public static final class Parser implements SinglePacketParser<ParkMovementRequest> {
        @Override
        public ParkMovementRequest parse(String input) throws ParsePacketException {
            if (input.length() < 2) {
                throw new ParsePacketException(code() + input, "Invalid park movement");
            }

            try {
                return new ParkMovementRequest(input.charAt(0), Integer.parseInt(input.substring(1)));
            } catch (NumberFormatException e) {
                throw new ParsePacketException(code() + input, "Invalid id", e);
            }
        }

        @Override
        public @MinLen(2) String code() {
            return "Ef";
        }
    }
}
