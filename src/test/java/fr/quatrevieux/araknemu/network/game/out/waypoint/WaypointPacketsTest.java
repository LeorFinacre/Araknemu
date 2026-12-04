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

package fr.quatrevieux.araknemu.network.game.out.waypoint;

import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WaypointPacketsTest {
    @Test
    void zaapList() {
        Map<Integer, Long> destinations = new LinkedHashMap<>();
        destinations.put(10300, 0L);
        destinations.put(10540, 530L);

        assertEquals("WC10340|10300;0|10540;530", new ZaapList(10340, destinations).toString());
        assertEquals("WC10340", new ZaapList(10340, Collections.emptyMap()).toString());
    }

    @Test
    void zaapiList() {
        Map<Integer, Long> destinations = new LinkedHashMap<>();
        destinations.put(10342, 20L);
        destinations.put(10343, 20L);

        assertEquals("Wc10340|10342;20|10343;20", new ZaapiList(10340, destinations).toString());
        assertEquals("Wc10340", new ZaapiList(10340, Collections.emptyMap()).toString());
    }

    @Test
    void simplePackets() {
        assertEquals("WV", new ZaapClosed().toString());
        assertEquals("WUE", new ZaapUseError().toString());
        assertEquals("Wv", new ZaapiClosed().toString());
        assertEquals("WuE", new ZaapiUseError().toString());
    }
}
