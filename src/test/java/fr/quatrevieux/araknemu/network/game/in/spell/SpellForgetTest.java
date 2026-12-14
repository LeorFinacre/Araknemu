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

package fr.quatrevieux.araknemu.network.game.in.spell;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpellForgetTest {
    @Test
    void parse() {
        SpellForget packet = new SpellForget.Parser().parse("123");

        assertEquals(123, packet.spellId());
        assertFalse(packet.cancelled());
    }

    @Test
    void parseCancel() {
        SpellForget packet = new SpellForget.Parser().parse("-1");

        assertEquals(-1, packet.spellId());
        assertTrue(packet.cancelled());
    }

    @Test
    void parseInvalid() {
        assertThrows(IllegalArgumentException.class, () -> new SpellForget.Parser().parse("-5"));
        assertThrows(IllegalArgumentException.class, () -> new SpellForget.Parser().parse("foo"));
    }

    @Test
    void code() {
        assertEquals("SF", new SpellForget.Parser().code());
    }
}
