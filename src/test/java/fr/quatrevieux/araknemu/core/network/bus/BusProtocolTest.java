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

package fr.quatrevieux.araknemu.core.network.bus;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BusProtocolTest {
    @Test
    void challenge() {
        assertEquals(64, BusProtocol.challenge().length());
        assertTrue(BusProtocol.challenge().matches("[0-9a-f]+"));
        assertNotEquals(BusProtocol.challenge(), BusProtocol.challenge());
    }

    @Test
    void signIsHmacSha256() {
        // HMAC-SHA256("key", "The quick brown fox jumps over the lazy dog")
        assertEquals(
            "f7bc83f430538424b13298e6aa6fb143ef4d59a14946175997479dbc2d1a3cd8",
            BusProtocol.sign("key", "The quick brown fox jumps over the lazy dog")
        );
    }

    @Test
    void verify() {
        final String challenge = BusProtocol.challenge();

        assertTrue(BusProtocol.verify("secret", challenge, BusProtocol.sign("secret", challenge)));
        assertFalse(BusProtocol.verify("secret", challenge, BusProtocol.sign("other", challenge)));
        assertFalse(BusProtocol.verify("secret", challenge, BusProtocol.sign("secret", BusProtocol.challenge())));
        assertFalse(BusProtocol.verify("secret", challenge, ""));
    }
}
