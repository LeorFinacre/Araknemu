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

import fr.quatrevieux.araknemu.core.network.parser.ParsePacketException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SendKeyCodeTest {
    @Test
    void parse() {
        SendKeyCode.Parser parser = new SendKeyCode.Parser();

        assertEquals("KK", parser.code());

        SendKeyCode packet = parser.parse("0|1234____");

        assertEquals(0, packet.type());
        assertEquals("1234____", packet.code());

        packet = parser.parse("1|-");

        assertEquals(1, packet.type());
        assertEquals("-", packet.code());
    }

    @Test
    void parseInvalid() {
        assertThrows(ParsePacketException.class, () -> new SendKeyCode.Parser().parse("invalid"));
        assertThrows(ParsePacketException.class, () -> new SendKeyCode.Parser().parse("a|1234"));
    }
}
