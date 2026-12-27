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

package fr.quatrevieux.araknemu.network.game.in.alignment;

import fr.quatrevieux.araknemu.core.network.parser.ParsePacketException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConquestRequestsTest {
    @Test
    void parsers() {
        assertEquals("CB", new ConquestBonusRequest.Parser().code());
        assertNotNull(new ConquestBonusRequest.Parser().parse(""));
        assertEquals("Cb", new ConquestBalanceRequest.Parser().code());
        assertNotNull(new ConquestBalanceRequest.Parser().parse(""));
        assertEquals("CW", new ConquestWorldRequest.Parser().code());
        assertTrue(new ConquestWorldRequest.Parser().parse("J").join());
        assertFalse(new ConquestWorldRequest.Parser().parse("V").join());
        assertThrows(ParsePacketException.class, () -> new ConquestWorldRequest.Parser().parse("X"));
    }

    @Test
    void prismParsers() {
        assertEquals("CI", new PrismDefenseRequest.Parser().code());
        assertTrue(new PrismDefenseRequest.Parser().parse("J").join());
        assertFalse(new PrismDefenseRequest.Parser().parse("V").join());
        assertThrows(ParsePacketException.class, () -> new PrismDefenseRequest.Parser().parse("X"));

        assertEquals("CF", new PrismFightRequest.Parser().code());
        assertEquals(new PrismFightRequest(PrismFightRequest.Action.JOIN, null), new PrismFightRequest.Parser().parse("J"));
        assertEquals(new PrismFightRequest(PrismFightRequest.Action.LEAVE, null), new PrismFightRequest.Parser().parse("V"));
        assertEquals(new PrismFightRequest(PrismFightRequest.Action.SWITCH, 123), new PrismFightRequest.Parser().parse("S123"));
        assertThrows(ParsePacketException.class, () -> new PrismFightRequest.Parser().parse(""));
        assertThrows(ParsePacketException.class, () -> new PrismFightRequest.Parser().parse("X"));
        assertThrows(ParsePacketException.class, () -> new PrismFightRequest.Parser().parse("Sabc"));
    }
}
