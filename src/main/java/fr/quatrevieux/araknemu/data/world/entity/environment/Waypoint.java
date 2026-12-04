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
 * A waypoint is a zaap or a zaapi, used to travel between maps
 */
public final class Waypoint {
    private final @NonNegative int mapId;
    private final @NonNegative int cellId;
    private final Type type;

    public Waypoint(@NonNegative int mapId, @NonNegative int cellId, Type type) {
        this.mapId = mapId;
        this.cellId = cellId;
        this.type = type;
    }

    /**
     * The map of the waypoint (primary key, with the type)
     * This is the identifier of the waypoint sent to the client
     */
    public @NonNegative int mapId() {
        return mapId;
    }

    /**
     * The cell where the player is teleported when using this waypoint as destination
     * This cell should be walkable, near the waypoint object
     */
    public @NonNegative int cellId() {
        return cellId;
    }

    public Type type() {
        return type;
    }

    public static enum Type {
        /**
         * Zaap : travel to known zaaps of the world
         */
        ZAAP,

        /**
         * Zaapi : travel inside a city
         */
        ZAAPI,
    }
}
