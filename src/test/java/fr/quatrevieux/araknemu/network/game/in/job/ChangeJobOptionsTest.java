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

package fr.quatrevieux.araknemu.network.game.in.job;

import fr.quatrevieux.araknemu.core.network.parser.ParsePacketException;
import fr.quatrevieux.araknemu.network.game.in.exchange.CrafterListRequest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ChangeJobOptionsTest {
    @Test
    void parse() {
        ChangeJobOptions.Parser parser = new ChangeJobOptions.Parser();
        ChangeJobOptions packet = parser.parse("1|5|3");

        assertEquals("JO", parser.code());
        assertEquals(1, packet.index());
        assertEquals(5, packet.options());
        assertEquals(3, packet.minSlots());
        assertThrows(ParsePacketException.class, () -> parser.parse("1|5"));
        assertThrows(ParsePacketException.class, () -> parser.parse("1|a|3"));
    }

    @Test
    void parseCrafterListRequest() {
        CrafterListRequest.Parser parser = new CrafterListRequest.Parser();

        assertEquals("EJF", parser.code());
        assertEquals(11, parser.parse("11").jobId());
        assertThrows(ParsePacketException.class, () -> parser.parse("a"));
    }
}
