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

package fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.prison;

import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InsidePrisonTest extends GameBaseCase {
    private ExplorationMap map;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushMaps().pushSubAreas().pushAreas();
        map = container.get(ExplorationMapService.class).load(10300);
    }

    @Test
    void cellsReachableFromTheArrivalCell() {
        InsidePrison inside = new InsidePrison(293);

        assertTrue(map.get(293).walkable());
        assertTrue(inside.test(map.get(293)));

        // The walkable neighbours of the arrival cell are inside
        for (int neighbour : new int[] {279, 307, 308}) {
            assertEquals(map.get(neighbour).walkable(), inside.test(map.get(neighbour)));
        }

        int count = 0;

        for (int cell = 0; cell < map.size(); ++cell) {
            if (inside.test(map.get(cell))) {
                ++count;
            }
        }

        assertTrue(count > 1);

        // Not walkable : not inside
        assertFalse(map.get(278).walkable());
        assertFalse(inside.test(map.get(278)));
        assertFalse(inside.test(map.get(263)));
    }

    @Test
    void arrivalCellOutOfTheMap() {
        InsidePrison inside = new InsidePrison(5000);

        assertFalse(inside.test(map.get(263)));
    }
}
