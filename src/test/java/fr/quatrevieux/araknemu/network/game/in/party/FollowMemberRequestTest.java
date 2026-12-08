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

package fr.quatrevieux.araknemu.network.game.in.party;

import fr.quatrevieux.araknemu.core.network.parser.ParsePacketException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FollowMemberRequestTest {
    @Test
    void code() {
        assertEquals("PF", new FollowMemberRequest.Parser(false).code());
        assertEquals("PG", new FollowMemberRequest.Parser(true).code());
    }

    @Test
    void parseFollow() {
        FollowMemberRequest packet = new FollowMemberRequest.Parser(false).parse("+42");

        assertTrue(packet.start());
        assertEquals(42, packet.memberId());
        assertFalse(packet.all());
    }

    @Test
    void parseStopFollowAll() {
        FollowMemberRequest packet = new FollowMemberRequest.Parser(true).parse("-42");

        assertFalse(packet.start());
        assertEquals(42, packet.memberId());
        assertTrue(packet.all());
    }

    @Test
    void parseInvalid() {
        FollowMemberRequest.Parser parser = new FollowMemberRequest.Parser(false);

        assertThrows(ParsePacketException.class, () -> parser.parse(""));
        assertThrows(ParsePacketException.class, () -> parser.parse("+"));
        assertThrows(ParsePacketException.class, () -> parser.parse("42"));
        assertThrows(ParsePacketException.class, () -> parser.parse("+abc"));
    }
}
