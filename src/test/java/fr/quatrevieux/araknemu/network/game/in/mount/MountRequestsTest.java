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

package fr.quatrevieux.araknemu.network.game.in.mount;

import fr.quatrevieux.araknemu.core.network.parser.ParsePacketException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MountRequestsTest {
    @Test
    void details() {
        assertEquals("Rd", new MountDetailsRequest.Parser().code());
        assertEquals(12, new MountDetailsRequest.Parser().parse("12|1234567").mountId());
        assertEquals(12, new MountDetailsRequest.Parser().parse("12").mountId());
        assertThrows(ParsePacketException.class, () -> new MountDetailsRequest.Parser().parse("a|12"));
    }

    @Test
    void ride() {
        assertEquals("Rr", new RideMountRequest.Parser().code());
        assertNotNull(new RideMountRequest.Parser().parse(""));
    }

    @Test
    void rename() {
        assertEquals("Rn", new RenameMountRequest.Parser().code());
        assertEquals("Rapide", new RenameMountRequest.Parser().parse("Rapide").name());
    }

    @Test
    void xpPercent() {
        assertEquals("Rx", new MountXpPercentRequest.Parser().code());
        assertEquals(40, new MountXpPercentRequest.Parser().parse("40").percent());
        assertThrows(ParsePacketException.class, () -> new MountXpPercentRequest.Parser().parse("a"));
    }

    @Test
    void free() {
        assertEquals("Rf", new FreeMountRequest.Parser().code());
        assertNotNull(new FreeMountRequest.Parser().parse(""));
    }

    @Test
    void castrate() {
        assertEquals("Rc", new CastrateMountRequest.Parser().code());
        assertNotNull(new CastrateMountRequest.Parser().parse(""));
    }

    @Test
    void shedMovement() {
        assertEquals("Er", new ShedMovementRequest.Parser().code());

        ShedMovementRequest request = new ShedMovementRequest.Parser().parse("C123");

        assertEquals('C', request.action());
        assertEquals(123, request.id());
        assertThrows(ParsePacketException.class, () -> new ShedMovementRequest.Parser().parse("C"));
        assertThrows(ParsePacketException.class, () -> new ShedMovementRequest.Parser().parse("Cab"));
    }

    @Test
    void parkMovement() {
        fr.quatrevieux.araknemu.network.game.in.mount.ParkMovementRequest.Parser parser = new fr.quatrevieux.araknemu.network.game.in.mount.ParkMovementRequest.Parser();

        assertEquals("Ef", parser.code());
        assertEquals('p', parser.parse("p12").action());
        assertEquals(12, parser.parse("p12").id());
        assertThrows(fr.quatrevieux.araknemu.core.network.parser.ParsePacketException.class, () -> parser.parse("p"));
        assertThrows(fr.quatrevieux.araknemu.core.network.parser.ParsePacketException.class, () -> parser.parse("pa"));
    }
}
