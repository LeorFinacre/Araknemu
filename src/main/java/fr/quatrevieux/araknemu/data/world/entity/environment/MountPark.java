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

package fr.quatrevieux.araknemu.data.world.entity.environment;

import org.checkerframework.checker.index.qual.NonNegative;

/**
 * A mount park, which can be bought by a guild
 * There is at most one mount park per map
 */
public final class MountPark {
    private final @NonNegative int mapId;
    private final @NonNegative int mountCapacity;
    private final @NonNegative int itemCapacity;
    private final @NonNegative long price;
    private final @NonNegative int mountCell;
    private final int[] cells;

    public MountPark(@NonNegative int mapId, @NonNegative int mountCapacity, @NonNegative int itemCapacity, @NonNegative long price, @NonNegative int mountCell, int[] cells) {
        this.mapId = mapId;
        this.mountCapacity = mountCapacity;
        this.itemCapacity = itemCapacity;
        this.price = price;
        this.mountCell = mountCell;
        this.cells = cells;
    }

    public MountPark(@NonNegative int mapId, @NonNegative int mountCapacity, @NonNegative int itemCapacity, @NonNegative long price) {
        this(mapId, mountCapacity, itemCapacity, price, 0, new int[0]);
    }

    /**
     * The cell where the mounts appear when they are put into the park
     */
    public @NonNegative int mountCell() {
        return mountCell;
    }

    /**
     * The cells inside the park
     */
    public int[] cells() {
        return cells;
    }

    /**
     * The map of the mount park (primary key)
     */
    public @NonNegative int mapId() {
        return mapId;
    }

    /**
     * The maximum number of mounts in the park
     */
    public @NonNegative int mountCapacity() {
        return mountCapacity;
    }

    /**
     * The maximum number of breeding items in the park
     */
    public @NonNegative int itemCapacity() {
        return itemCapacity;
    }

    /**
     * The base price of the park, used when the park has no owner
     * A price of 0 means that the park is public : it cannot be bought
     */
    public @NonNegative long price() {
        return price;
    }

    /**
     * Check if the park is public
     * A public park cannot be bought nor sold
     */
    public boolean isPublic() {
        return price == 0;
    }
}
