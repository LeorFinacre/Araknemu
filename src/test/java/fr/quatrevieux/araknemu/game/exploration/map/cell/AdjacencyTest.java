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

package fr.quatrevieux.araknemu.game.exploration.map.cell;

import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AdjacencyTest extends GameBaseCase {
    private ExplorationMap map;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushMaps().pushSubAreas().pushAreas();
        map = container.get(ExplorationMapService.class).load(10300);
    }

    @Test
    void adjacentOnAllDirections() {
        for (int offset : new int[] {-29, -15, -14, -1, 1, 14, 15, 29}) {
            assertTrue(Adjacency.adjacent(map.get(267), map.get(267 + offset)), "offset " + offset);
            assertTrue(Adjacency.adjacent(map.get(267), 267 + offset), "offset " + offset);
        }
    }

    @Test
    void notAdjacent() {
        assertFalse(Adjacency.adjacent(map.get(267), map.get(267)));
        assertFalse(Adjacency.adjacent(map.get(267), map.get(269)));
        assertFalse(Adjacency.adjacent(map.get(267), map.get(297)));
        assertFalse(Adjacency.adjacent(map.get(267), map.get(237)));
        assertFalse(Adjacency.adjacent(map.get(267), map.get(400)));
    }

    @Test
    void invalidCellId() {
        assertFalse(Adjacency.adjacent(map.get(0), -1));
        assertFalse(Adjacency.adjacent(map.get(478), 1000));
    }

    @Test
    void otherMap() {
        ExplorationMap other = container.get(ExplorationMapService.class).load(10340);

        assertFalse(Adjacency.adjacent(map.get(267), other.get(268)));
    }
}
