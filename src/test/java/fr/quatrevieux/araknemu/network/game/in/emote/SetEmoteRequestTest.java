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

package fr.quatrevieux.araknemu.network.game.in.emote;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SetEmoteRequestTest {
    private final SetEmoteRequest.Parser parser = new SetEmoteRequest.Parser();

    @Test
    void code() {
        assertEquals("eU", parser.code());
    }

    @Test
    void parse() {
        assertEquals(1, parser.parse("1").emote());
        assertEquals(19, parser.parse("19").emote());
    }

    @Test
    void parseInvalid() {
        assertThrows(NumberFormatException.class, () -> parser.parse("foo"));
        assertThrows(IllegalArgumentException.class, () -> parser.parse("-1"));
    }
}
