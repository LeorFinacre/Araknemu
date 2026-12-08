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

package fr.quatrevieux.araknemu.game.mountpark;

import fr.arakne.utils.maps.constant.Direction;
import fr.quatrevieux.araknemu.game.exploration.creature.ExplorationCreature;
import fr.quatrevieux.araknemu.game.exploration.creature.Operation;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.cell.ExplorationMapCell;
import fr.quatrevieux.araknemu.game.mount.GameMount;
import fr.quatrevieux.araknemu.game.world.creature.Sprite;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * A mount stored into a mount park, displayed on the park map
 */
public final class ParkMount implements ExplorationCreature {
    private final GameMount mount;
    private final String ownerName;
    private final ExplorationMap map;
    private final int[] parkCells;
    private volatile int cell;
    private final Direction orientation = Direction.SOUTH_EAST;
    private final Sprite sprite;

    @SuppressWarnings({"assignment", "argument"})
    public ParkMount(GameMount mount, String ownerName, ExplorationMap map, int cell, int[] parkCells) {
        this.mount = mount;
        this.ownerName = ownerName;
        this.map = map;
        this.cell = cell;
        mount.entity().setParkCell(cell);
        this.parkCells = parkCells;
        this.sprite = new ParkMountSprite(this);
    }

    @Override
    public Sprite sprite() {
        return sprite;
    }

    @Override
    public int id() {
        return Sprite.Type.MOUNT_PARK.toSpriteId(mount.id());
    }

    @Override
    @SuppressWarnings("argument") // The cell is checked by the service
    public ExplorationMapCell cell() {
        return map.get(cell);
    }

    @Override
    public Direction orientation() {
        return orientation;
    }

    @Override
    public <R> @Nullable R apply(Operation<R> operation) {
        return operation.onCreature(this);
    }

    /**
     * The stored mount
     */
    public GameMount mount() {
        return mount;
    }

    /**
     * The name of the mount owner
     */
    public String ownerName() {
        return ownerName;
    }

    /**
     * Change the cell of the mount, after a move
     */
    public void setCell(int cell) {
        this.cell = cell;
        mount.entity().setParkCell(cell);
    }

    /**
     * Check if the cell is inside the park
     * If the cells of the park are not known, all the walkable cells are accepted
     */
    public boolean inPark(ExplorationMapCell cell) {
        if (!cell.walkable()) {
            return false;
        }

        if (parkCells.length == 0) {
            return true;
        }

        for (int parkCell : parkCells) {
            if (parkCell == cell.id()) {
                return true;
            }
        }

        return false;
    }

    /**
     * The park map
     */
    public ExplorationMap map() {
        return map;
    }
}
