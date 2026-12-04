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

import fr.arakne.utils.maps.CoordinateCell;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;

/**
 * Utility for check if a cell is next to another one
 * A cell is adjacent to another one if it can be reached in one step, whatever the direction (i.e. 8 directions)
 * This is used to simulate that a player touches an object placed on a non-walkable cell
 */
public final class Adjacency {
    private Adjacency() {
        // Utility class
    }

    /**
     * Check if the two cells are adjacent
     * A cell is not adjacent to itself
     *
     * @param first The first cell
     * @param second The second cell
     *
     * @return true if cells are on the same map, and next to each other
     */
    public static boolean adjacent(ExplorationMapCell first, ExplorationMapCell second) {
        if (first.map() != second.map() || first.id() == second.id()) {
            return false;
        }

        final CoordinateCell<ExplorationMapCell> firstCoordinate = first.coordinate();
        final CoordinateCell<ExplorationMapCell> secondCoordinate = second.coordinate();

        return Math.abs(firstCoordinate.x() - secondCoordinate.x()) <= 1
            && Math.abs(firstCoordinate.y() - secondCoordinate.y()) <= 1
        ;
    }

    /**
     * Check if the cell is adjacent to the given cell id of the same map
     *
     * @param cell The cell to check
     * @param other The other cell id
     *
     * @return true if cells are next to each other. If the other cell id is invalid, return false
     */
    public static boolean adjacent(ExplorationMapCell cell, int other) {
        final ExplorationMap map = cell.map();

        if (other < 0 || other >= map.size()) {
            return false;
        }

        return adjacent(cell, map.get(other));
    }
}
