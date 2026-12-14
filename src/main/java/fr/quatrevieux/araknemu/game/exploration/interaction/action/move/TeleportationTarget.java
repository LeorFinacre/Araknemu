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
 * Copyright (c) 2017-2023 Vincent Quatrevieux
 */

package fr.quatrevieux.araknemu.game.exploration.interaction.action.move;

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.cell.ExplorationMapCell;
import org.checkerframework.checker.index.qual.IndexFor;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.dataflow.qual.Pure;

import java.util.function.IntPredicate;

/**
 * The teleportation target
 * This class is immutable, so a new instance is created when changing the target map or cell
 *
 * Usage:
 * <pre>
 *     // Configure the target
 *     TeleportationTarget target = new TeleportationTarget(map, cell);
 *     target = target.withMap(newMap);
 *     target = target.withCell(newCell);
 *     target = target.ensureCellWalkable();
 *
 *     // Start the teleportation
 *     player.interactions().start(new Teleportation(player, target));
 * </pre>
 */
public final class TeleportationTarget {
    private final ExplorationMap map;
    private final @NonNegative int cell;

    public TeleportationTarget(ExplorationMap map, @NonNegative int cell) {
        this.map = map;
        this.cell = cell;
    }

    /**
     * Define the target map
     */
    public TeleportationTarget withMap(ExplorationMap map) {
        return new TeleportationTarget(map, cell);
    }

    /**
     * Define the target cell id
     *
     * Note: the validity of the cell is not checked, call {@link #ensureCellWalkable()} to ensure the cell is walkable
     */
    public TeleportationTarget withCell(@NonNegative int cell) {
        return new TeleportationTarget(map, cell);
    }

    /**
     * Ensure the target cell is valid and walkable
     * If the defined cell is not walkable, the nearest walkable cell will be used instead
     * If the defined cell is not on the map, the first walkable cell of the map is used
     *
     * @return a new instance with a valid walkable cell (can be the same instance if the cell is already valid)
     */
    public TeleportationTarget ensureCellWalkable() {
        final int target = walkableCell(cellId -> true);

        if (target < 0) {
            throw new IllegalStateException("No walkable cell can be found on map " + map.id());
        }

        return target == cell ? this : new TeleportationTarget(map, target);
    }

    /**
     * Ensure the target cell is valid, walkable and allowed
     * Works like {@link #ensureCellWalkable()}, but the cells refused by the filter are not used, unless no other walkable cell exists
     *
     * @param allowed Filter on the cell id. Return false to forbid the cell (ex: cells of a mount park)
     *
     * @return a new instance with a valid walkable cell (can be the same instance if the cell is already valid)
     */
    public TeleportationTarget ensureCellWalkable(IntPredicate allowed) {
        final int target = walkableCell(allowed);

        if (target < 0) {
            return ensureCellWalkable();
        }

        return target == cell ? this : new TeleportationTarget(map, target);
    }

    /**
     * Find the walkable and allowed cell to use : the current one, the nearest one, or the first one of the map if the current cell is not on the map
     *
     * @return The cell id, or -1 if no cell can be found
     */
    private int walkableCell(IntPredicate allowed) {
        final ExplorationMap map = map();

        if (cell >= map.size()) {
            return firstWalkableCell(map, allowed);
        }

        final ExplorationMapCell origin = map.get(cell);

        if (origin.walkable() && allowed.test(cell)) {
            return cell;
        }

        int target = -1;
        int targetDistance = Integer.MAX_VALUE;

        for (int cellId = 0; cellId < map.size(); ++cellId) {
            final ExplorationMapCell candidate = map.get(cellId);

            if (candidate.walkable() && allowed.test(cellId)) {
                final int distance = origin.coordinate().distance(candidate);

                if (distance < targetDistance) {
                    target = cellId;
                    targetDistance = distance;
                }
            }
        }

        return target;
    }

    private static int firstWalkableCell(ExplorationMap map, IntPredicate allowed) {
        for (int cellId = 0; cellId < map.size(); ++cellId) {
            if (map.get(cellId).walkable() && allowed.test(cellId)) {
                return cellId;
            }
        }

        return -1;
    }

    /**
     * Check if the target cell is the given one
     * Unlike {@link #cell()}, the cell is not checked
     */
    public boolean hasCell(int cellId) {
        return cell == cellId;
    }

    /**
     * Get the target map
     */
    @Pure
    public ExplorationMap map() {
        return map;
    }

    /**
     * Get the target cell
     *
     * The cell is not checked, so it can be invalid
     * Use {@link #ensureCellWalkable()} to ensure the cell is walkable
     */
    @Pure
    public @NonNegative @IndexFor("map()") int cell() {
        if (cell >= map().size()) {
            throw new IllegalStateException("Invalid cell " + cell + " for map " + map.id());
        }

        return cell;
    }

    @Override
    public String toString() {
        return map.geolocation() + " (" + map.id() + ") at cell " + cell();
    }

    /**
     * Apply the teleportation to the player
     * This is a shortcut for {@code player.interactions().start(new Teleportation(player, this));}
     *
     * @param player the player to teleport
     */
    public void apply(ExplorationPlayer player) {
        player.interactions().push(new Teleportation(player, this));
    }
}
