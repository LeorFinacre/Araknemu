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

class GuildInformationRequestTest {
    private final GuildInformationRequest.Parser parser = new GuildInformationRequest.Parser();

    @Test
    void parse() {
        assertEquals(GuildInformationRequest.Type.GENERAL, parser.parse("G").type());
        assertEquals(GuildInformationRequest.Type.MEMBERS, parser.parse("M").type());
        assertEquals(GuildInformationRequest.Type.BOOSTS, parser.parse("B").type());
        assertEquals(GuildInformationRequest.Type.TAX_COLLECTORS, parser.parse("T").type());
        assertEquals(GuildInformationRequest.Type.LEAVE_TAX_COLLECTORS, parser.parse("TV").type());
        assertEquals(GuildInformationRequest.Type.MOUNT_PARKS, parser.parse("F").type());
        assertEquals(GuildInformationRequest.Type.HOUSES, parser.parse("H").type());
        assertEquals("gI", parser.code());
    }

    @Test
    void parseInvalid() {
        assertThrows(ParsePacketException.class, () -> parser.parse("Z"));
        assertThrows(ParsePacketException.class, () -> parser.parse(""));
    }
}
