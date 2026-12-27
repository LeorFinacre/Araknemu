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

package fr.quatrevieux.araknemu.network.game.out.alignment;

import fr.quatrevieux.araknemu.data.constant.Alignment;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConquestWorldDataTest {
    @Test
    void generateWithoutZones() {
        assertEquals("CW0|0|0||0|0|", new ConquestWorldData(0, 0, Collections.emptyList(), 0, Collections.emptyList()).toString());
    }

    @Test
    void generate() {
        assertEquals(
            "CW1|3|3|454,1,0,10540,1;1,-1,0,0,1;4,2,1,0,0|0|0|",
            new ConquestWorldData(1, 3, Arrays.asList(
                new ConquestWorldData.Zone(454, Alignment.BONTARIAN, false, 10540, true),
                new ConquestWorldData.Zone(1, Alignment.NONE, false, 0, true),
                new ConquestWorldData.Zone(4, Alignment.BRAKMARIAN, true, 0, false)
            ), 0, Collections.emptyList()).toString()
        );
    }

    @Test
    void generateWithVillages() {
        assertEquals(
            "CW1|1|17|454,1,0,10540,1|1|3|23,1,0,0;22,2,1,0;47,0,1,1",
            new ConquestWorldData(1, 17, Arrays.asList(
                new ConquestWorldData.Zone(454, Alignment.BONTARIAN, false, 10540, true)
            ), 1, Arrays.asList(
                new ConquestWorldData.Village(23, Alignment.BONTARIAN, false, false),
                new ConquestWorldData.Village(22, Alignment.BRAKMARIAN, true, false),
                new ConquestWorldData.Village(47, Alignment.NEUTRAL, true, true)
            )).toString()
        );
    }
}
