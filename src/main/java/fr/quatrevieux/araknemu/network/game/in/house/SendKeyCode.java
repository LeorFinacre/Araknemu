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

package fr.quatrevieux.araknemu.network.game.in.house;

import fr.quatrevieux.araknemu.core.network.parser.Packet;
import fr.quatrevieux.araknemu.core.network.parser.ParsePacketException;
import fr.quatrevieux.araknemu.core.network.parser.SinglePacketParser;
import org.checkerframework.common.value.qual.MinLen;

/**
 * Send the code entered on the code dialog
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Key.as
 */
public final class SendKeyCode implements Packet {
    private final int type;
    private final String code;

    public SendKeyCode(int type, String code) {
        this.type = type;
        this.code = code;
    }

    /**
     * The dialog type : 0 for unlock, 1 for change the code
     */
    public int type() {
        return type;
    }

    /**
     * The entered code
     * Empty slots are represented by "_", and "-" is sent when the player chooses to not use a code
     */
    public String code() {
        return code;
    }

    public static final class Parser implements SinglePacketParser<SendKeyCode> {
        @Override
        public SendKeyCode parse(String input) throws ParsePacketException {
            final String[] parts = input.split("\\|", 2);

            if (parts.length != 2) {
                throw new ParsePacketException(code() + input, "Invalid key code packet");
            }

            try {
                return new SendKeyCode(Integer.parseInt(parts[0]), parts[1]);
            } catch (NumberFormatException e) {
                throw new ParsePacketException(code() + input, "Invalid key code type", e);
            }
        }

        @Override
        public @MinLen(2) String code() {
            return "KK";
        }
    }
}
