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

package fr.quatrevieux.araknemu.network.game.in.guild;

import fr.quatrevieux.araknemu.core.network.parser.ParsePacketException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ChangeGuildMemberRequestTest {
    private final ChangeGuildMemberRequest.Parser parser = new ChangeGuildMemberRequest.Parser();

    @Test
    void parse() {
        ChangeGuildMemberRequest packet = parser.parse("5|3|10|24");

        assertEquals(5, packet.memberId());
        assertEquals(3, packet.rank());
        assertEquals(10, packet.experiencePercent());
        assertEquals(24, packet.rights());
        assertEquals("gP", parser.code());
    }

    @Test
    void parseInvalid() {
        assertThrows(ParsePacketException.class, () -> parser.parse("5|3|10"));
        assertThrows(ParsePacketException.class, () -> parser.parse("5|3|a|24"));
    }
}
