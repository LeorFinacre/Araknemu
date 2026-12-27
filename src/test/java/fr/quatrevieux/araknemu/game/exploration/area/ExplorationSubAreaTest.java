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

package fr.quatrevieux.araknemu.game.exploration.area;

import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.world.entity.environment.area.Area;
import fr.quatrevieux.araknemu.data.world.entity.environment.area.SubArea;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExplorationSubAreaTest {
    @Test
    void getters() {
        Area area = new Area(46, "Ile d'Otomaï", 0);
        ExplorationSubArea subArea = new ExplorationSubArea(new SubArea(454, 46, "Plaines herbeuses", true, Alignment.NONE), area);

        assertEquals(454, subArea.id());
        assertSame(area, subArea.area());
        assertTrue(subArea.conquestable());
        assertFalse(new ExplorationSubArea(new SubArea(440, 45, "Pitons rocheux", false, Alignment.NONE), area).conquestable());
    }

    @Test
    void isNeighbour() {
        Area area = new Area(0, "", 0);
        ExplorationSubArea subArea = new ExplorationSubArea(new SubArea(1, 0, "", true, Alignment.NONE, new int[] {2, 3}), area);

        assertTrue(subArea.isNeighbour(new ExplorationSubArea(new SubArea(2, 0, "", true, Alignment.NONE), area)));
        assertTrue(subArea.isNeighbour(new ExplorationSubArea(new SubArea(3, 0, "", true, Alignment.NONE), area)));
        assertFalse(subArea.isNeighbour(new ExplorationSubArea(new SubArea(4, 0, "", true, Alignment.NONE), area)));
    }

    @Test
    void conqueror() {
        ExplorationSubArea subArea = new ExplorationSubArea(new SubArea(3, 0, "", true, Alignment.BONTARIAN), new Area(0, "", 0));

        assertEquals(Alignment.BONTARIAN, subArea.alignment());
        assertEquals(Alignment.BONTARIAN, subArea.defaultAlignment());

        subArea.setConqueror(Alignment.BRAKMARIAN);
        assertEquals(Alignment.BRAKMARIAN, subArea.alignment());
        assertEquals(Alignment.BONTARIAN, subArea.defaultAlignment());

        subArea.setConqueror(null);
        assertEquals(Alignment.BONTARIAN, subArea.alignment());
    }
}
