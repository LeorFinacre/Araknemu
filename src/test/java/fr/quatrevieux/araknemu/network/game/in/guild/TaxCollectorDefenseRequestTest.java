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

class TaxCollectorDefenseRequestTest {
    @Test
    void join() {
        JoinTaxCollectorDefenseRequest.Parser parser = new JoinTaxCollectorDefenseRequest.Parser();

        assertEquals("gTJ", parser.code());
        assertEquals(123, parser.parse("123").taxCollectorId());
        assertThrows(ParsePacketException.class, () -> parser.parse("invalid"));
    }

    @Test
    void leave() {
        LeaveTaxCollectorDefenseRequest.Parser parser = new LeaveTaxCollectorDefenseRequest.Parser();

        assertEquals("gTV", parser.code());
        assertEquals(123, parser.parse("123").taxCollectorId());
        assertEquals(123, parser.parse("123|456").taxCollectorId());
        assertThrows(ParsePacketException.class, () -> parser.parse("invalid"));
    }
}
