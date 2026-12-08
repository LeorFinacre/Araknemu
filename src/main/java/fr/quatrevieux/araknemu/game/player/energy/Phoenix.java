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

package fr.quatrevieux.araknemu.game.player.energy;

import org.checkerframework.checker.index.qual.NonNegative;

/**
 * A phoenix statue, which resurrects the ghosts
 */
public final class Phoenix {
    private final @NonNegative int mapId;
    private final @NonNegative int cellId;
    private final int x;
    private final int y;

    public Phoenix(@NonNegative int mapId, @NonNegative int cellId, int x, int y) {
        this.mapId = mapId;
        this.cellId = cellId;
        this.x = x;
        this.y = y;
    }

    /**
     * The map of the statue
     */
    public @NonNegative int mapId() {
        return mapId;
    }

    /**
     * The cell of the statue
     */
    public @NonNegative int cellId() {
        return cellId;
    }

    /**
     * The x coordinate of the map
     */
    public int x() {
        return x;
    }

    /**
     * The y coordinate of the map
     */
    public int y() {
        return y;
    }
}
