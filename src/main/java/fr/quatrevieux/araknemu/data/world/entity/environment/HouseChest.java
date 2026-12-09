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
 * A chest placed inside a house, or a public chest (i.e. a trash can) when its house id is {@link HouseChest#NO_HOUSE}
 * The chest is an interactive object, identified by its position
 */
public final class HouseChest {
    /**
     * House id of the public chests, which do not belong to a house (i.e. the trash cans)
     */
    public static final int NO_HOUSE = 0;

    private final @NonNegative int id;
    private final @NonNegative int houseId;
    private final Position position;

    public HouseChest(@NonNegative int id, @NonNegative int houseId, Position position) {
        this.id = id;
        this.houseId = houseId;
        this.position = position;
    }

    /**
     * The chest id
     */
    public @NonNegative int id() {
        return id;
    }

    /**
     * The house which contains the chest, or {@link HouseChest#NO_HOUSE} for a public chest
     *
     * @see House#id()
     */
    public @NonNegative int houseId() {
        return houseId;
    }

    /**
     * Position of the chest interactive object
     */
    public Position position() {
        return position;
    }
}
