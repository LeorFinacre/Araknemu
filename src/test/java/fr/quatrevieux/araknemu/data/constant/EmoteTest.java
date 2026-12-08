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

package fr.quatrevieux.araknemu.data.constant;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EmoteTest {
    @Test
    void bit() {
        assertEquals(1, Emote.SIT.bit());
        assertEquals(2, Emote.BYE.bit());
        assertEquals(262144, Emote.REST.bit());
        assertEquals(8388608, Emote.KROS.bit());
    }

    @Test
    void byId() {
        assertSame(Emote.SIT, Emote.byId(1));
        assertSame(Emote.REST, Emote.byId(19));
        assertSame(Emote.KROS, Emote.byId(24));
        assertNull(Emote.byId(0));
        assertNull(Emote.byId(17));
        assertNull(Emote.byId(404));
    }

    @Test
    void isStatic() {
        assertTrue(Emote.SIT.isStatic());
        assertTrue(Emote.REST.isStatic());
        assertTrue(Emote.CROSS_ARMS.isStatic());
        assertFalse(Emote.BYE.isStatic());
    }

    @Test
    void boostsLifeRegeneration() {
        assertTrue(Emote.SIT.boostsLifeRegeneration());
        assertTrue(Emote.REST.boostsLifeRegeneration());
        assertFalse(Emote.CROSS_ARMS.boostsLifeRegeneration());
        assertFalse(Emote.BYE.boostsLifeRegeneration());
    }
}
