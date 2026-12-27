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

class PrismListTest {
    @Test
    void generate() {
        final Map<Integer, PrismList.Destination> destinations = new LinkedHashMap<>();
        destinations.put(10340, new PrismList.Destination(0, false));
        destinations.put(10540, new PrismList.Destination(120, true));

        assertEquals("Wp10340|10340;0|10540;120*", new PrismList(10340, destinations).toString());
        assertEquals("Wp10340", new PrismList(10340, Collections.emptyMap()).toString());
    }
}
