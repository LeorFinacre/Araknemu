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

package fr.quatrevieux.araknemu.network.game.in.exchange.movement;

import fr.quatrevieux.araknemu.core.network.parser.ParsePacketException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PaymentMovementTest {
    private final PaymentMovement.Parser parser = new PaymentMovement.Parser();

    @Test
    void parseItem() {
        PaymentMovement packet = parser.parse("1O+12|5");

        assertEquals("EP", parser.code());
        assertEquals(1, packet.payment());
        assertFalse(packet.kamas());
        assertEquals(12, packet.id());
        assertEquals(5, packet.quantity());

        packet = parser.parse("2O-12|3");

        assertEquals(2, packet.payment());
        assertEquals(-3, packet.quantity());
    }

    @Test
    void parseKamas() {
        PaymentMovement packet = parser.parse("2G150");

        assertEquals(2, packet.payment());
        assertTrue(packet.kamas());
        assertEquals(150, packet.quantity());
        assertEquals(0, parser.parse("1G-5").quantity());
    }

    @Test
    void parseInvalid() {
        assertThrows(ParsePacketException.class, () -> parser.parse(""));
        assertThrows(ParsePacketException.class, () -> parser.parse("3G10"));
        assertThrows(ParsePacketException.class, () -> parser.parse("1X10"));
        assertThrows(ParsePacketException.class, () -> parser.parse("1Gabc"));
    }
}
