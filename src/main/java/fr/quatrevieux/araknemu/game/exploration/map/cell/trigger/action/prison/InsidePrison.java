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

import fr.arakne.utils.maps.constant.Direction;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.cell.ExplorationMapCell;
import org.checkerframework.checker.index.qual.NonNegative;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

/**
 * Check if a cell is inside the prison, behind the bars
 * The inside cells are the cells reachable from the arrival cell of the prisoners without crossing the bars
 *
 * Used to make the bars a one way passage : the prisoners can go out when the bars are opened, but nobody can enter
 */
public final class InsidePrison implements Predicate<ExplorationMapCell> {
    private final @NonNegative int arrivalCell;
    private final Map<Integer, Set<Integer>> insideCellsByMap = new ConcurrentHashMap<>();

    /**
     * @param arrivalCell The cell where the prisoners arrive
     */
    public InsidePrison(@NonNegative int arrivalCell) {
        this.arrivalCell = arrivalCell;
    }

    @Override
    public boolean test(ExplorationMapCell cell) {
        return insideCellsByMap.computeIfAbsent(cell.map().id(), id -> insideCells(cell.map())).contains(cell.id());
    }

    /**
     * Compute the cells reachable from the arrival cell, using the walkable state of the map data (the bars are not walkable)
     */
    private Set<Integer> insideCells(ExplorationMap map) {
        if (arrivalCell >= map.size()) {
            return Collections.emptySet();
        }

        final int width = map.dimensions().width();
        final Set<Integer> inside = new HashSet<>();
        final Deque<Integer> toVisit = new ArrayDeque<>();

        inside.add(arrivalCell);
        toVisit.add(arrivalCell);

        while (!toVisit.isEmpty()) {
            final int current = toVisit.removeFirst();

            for (Direction direction : Direction.restrictedDirections()) {
                final int next = current + direction.nextCellIncrement(width);

                if (next >= 0 && next < map.size() && !inside.contains(next) && map.get(next).walkable()) {
                    inside.add(next);
                    toVisit.add(next);
                }
            }
        }

        return inside;
    }
}
