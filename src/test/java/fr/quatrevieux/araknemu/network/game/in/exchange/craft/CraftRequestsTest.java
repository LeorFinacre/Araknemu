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

package fr.quatrevieux.araknemu.network.game.in.exchange.craft;

import fr.quatrevieux.araknemu.core.network.parser.ParsePacketException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CraftRequestsTest {
    @Test
    void repeat() {
        assertEquals("EMR", new RepeatCraftRequest.Parser().code());
        assertEquals(4, new RepeatCraftRequest.Parser().parse("4").count());
        assertThrows(ParsePacketException.class, () -> new RepeatCraftRequest.Parser().parse("invalid"));
    }

    @Test
    void stopRepeat() {
        assertEquals("EMr", new StopRepeatCraftRequest.Parser().code());
        assertInstanceOf(StopRepeatCraftRequest.class, new StopRepeatCraftRequest.Parser().parse(""));
    }

    @Test
    void replay() {
        assertEquals("EL", new ReplayCraftRequest.Parser().code());
        assertInstanceOf(ReplayCraftRequest.class, new ReplayCraftRequest.Parser().parse(""));
    }
}
