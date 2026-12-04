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

import fr.arakne.utils.maps.CoordinateCell;
import fr.arakne.utils.maps.path.Decoder;
import fr.arakne.utils.maps.path.Path;
import fr.arakne.utils.maps.path.PathException;
import fr.arakne.utils.value.helper.RandomUtil;
import fr.quatrevieux.araknemu.game.exploration.map.cell.ExplorationMapCell;
import org.checkerframework.checker.index.qual.Positive;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Generate random paths for creatures which wander on the map (i.e. monster groups or tax collectors)
 */
public final class RandomMovement {
    private final RandomUtil random;
    private final @Positive int maxDistance;

    /**
     * @param random The random generator
     * @param maxDistance Maximum distance between the current cell and the target cell
     */
    public RandomMovement(RandomUtil random, @Positive int maxDistance) {
        this.random = random;
        this.maxDistance = maxDistance;
    }

    /**
     * Generate a path from the current cell to a random free cell
     *
     * @param currentCell The current creature cell
     *
     * @return The path, or empty if there is no free cell or no path is found
     */
    public Optional<Path<ExplorationMapCell>> path(ExplorationMapCell currentCell) {
        return targetCell(currentCell).map(target -> {
            try {
                return new Decoder<>(target.map())
                    .pathfinder()
                    .exploredCellLimit(50)
                    .findPath(currentCell, target)
                ;
            } catch (PathException e) {
                // Ignore exception
                return null;
            }
        });
    }

    private Optional<ExplorationMapCell> targetCell(ExplorationMapCell currentCell) {
        final CoordinateCell<ExplorationMapCell> currentCoordinates = currentCell.coordinate();
        final List<ExplorationMapCell> cells = new ArrayList<>();
        final ExplorationMap map = currentCell.map();

        for (int id = 0; id < map.size(); ++id) {
            final ExplorationMapCell cell = map.get(id);

            if (cell.free() && currentCoordinates.distance(cell) <= maxDistance) {
                cells.add(cell);
            }
        }

        return cells.isEmpty() ? Optional.empty() : Optional.of(random.of(cells));
    }
}
