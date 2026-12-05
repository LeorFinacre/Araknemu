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

import fr.quatrevieux.araknemu.data.value.Position;
import org.checkerframework.checker.index.qual.NonNegative;

/**
 * A house which can be bought by an account
 * The house identifier, doors and indoor maps are defined in the client "houses" lang file
 */
public final class House {
    private final @NonNegative int id;
    private final Position[] doors;
    private final Position entrance;
    private final @NonNegative long price;

    public House(@NonNegative int id, Position[] doors, Position entrance, @NonNegative long price) {
        this.id = id;
        this.doors = doors;
        this.entrance = entrance;
        this.price = price;
    }

    /**
     * The house id, as defined in the client lang file
     */
    public @NonNegative int id() {
        return id;
    }

    /**
     * The doors of the house, on outdoor maps
     * The position cell is the cell of the door interactive object
     */
    public Position[] doors() {
        return doors;
    }

    /**
     * The position where the player is teleported when entering the house
     */
    public Position entrance() {
        return entrance;
    }

    /**
     * The base price of the house, used when the house has no owner
     */
    public @NonNegative long price() {
        return price;
    }
}
