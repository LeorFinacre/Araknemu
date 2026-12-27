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

package fr.quatrevieux.araknemu.game.exploration.map;

import fr.arakne.utils.maps.path.Path;
import fr.arakne.utils.value.helper.RandomUtil;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.map.cell.ExplorationMapCell;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RandomMovementTest extends GameBaseCase {
    private ExplorationMap map;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushMaps().pushSubAreas().pushAreas();
        map = container.get(ExplorationMapService.class).load(10340);
    }

    @Test
    void path() {
        RandomMovement movement = new RandomMovement(new RandomUtil(), 3);

        for (int i = 0; i < 20; ++i) {
            Optional<Path<ExplorationMapCell>> path = movement.path(map.get(123));

            if (!path.isPresent()) {
                continue;
            }

            assertEquals(123, path.get().first().cell().id());
            assertTrue(path.get().target().free());
            assertTrue(map.get(123).coordinate().distance(path.get().target()) <= 3);
        }
    }

    @Test
    void pathShouldAvoidExcludedCells() {
        java.util.Set<Integer> excluded = new java.util.HashSet<>();

        for (int id = 124; id < map.size(); ++id) {
            excluded.add(id);
        }

        RandomMovement movement = new RandomMovement(new RandomUtil(), 3, m -> excluded);
        int found = 0;

        for (int i = 0; i < 50; ++i) {
            Optional<Path<ExplorationMapCell>> path = movement.path(map.get(123));

            if (!path.isPresent()) {
                continue;
            }

            ++found;

            for (fr.arakne.utils.maps.path.PathStep<ExplorationMapCell> step : path.get()) {
                assertTrue(step.cell().id() <= 123);
            }
        }

        assertTrue(found > 0);
    }
}
