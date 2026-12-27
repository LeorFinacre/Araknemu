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

package fr.quatrevieux.araknemu.network.game.out.area;

import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.world.entity.environment.area.Area;
import fr.quatrevieux.araknemu.data.world.entity.environment.area.SubArea;
import fr.quatrevieux.araknemu.game.exploration.area.ExplorationSubArea;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SubAreaAlignmentChangedTest {
    @Test
    void generate() {
        ExplorationSubArea subArea = new ExplorationSubArea(new SubArea(454, 46, "", true, Alignment.NONE), new Area(46, "", 0));

        assertEquals("am454|-1|0", new SubAreaAlignmentChanged(subArea, false).toString());

        subArea.setConqueror(Alignment.BRAKMARIAN);

        assertEquals("am454|2|0", new SubAreaAlignmentChanged(subArea, false).toString());
        assertEquals("am454|2|1", new SubAreaAlignmentChanged(subArea, true).toString());
    }
}
