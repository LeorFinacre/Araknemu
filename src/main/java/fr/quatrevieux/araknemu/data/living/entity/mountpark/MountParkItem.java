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

package fr.quatrevieux.araknemu.data.living.entity.mountpark;

import org.checkerframework.checker.index.qual.NonNegative;

/**
 * A breeding item placed into a mount park
 */
public final class MountParkItem {
    private final @NonNegative int mapId;
    private final int serverId;
    private final @NonNegative int cellId;
    private final int itemTemplateId;
    private @NonNegative int durability;
    private final @NonNegative int maxDurability;

    public MountParkItem(@NonNegative int mapId, int serverId, @NonNegative int cellId, int itemTemplateId, @NonNegative int durability, @NonNegative int maxDurability) {
        this.mapId = mapId;
        this.serverId = serverId;
        this.cellId = cellId;
        this.itemTemplateId = itemTemplateId;
        this.durability = durability;
        this.maxDurability = maxDurability;
    }

    /**
     * The map of the mount park
     */
    public @NonNegative int mapId() {
        return mapId;
    }

    public int serverId() {
        return serverId;
    }

    /**
     * The cell where the item is placed
     */
    public @NonNegative int cellId() {
        return cellId;
    }

    public int itemTemplateId() {
        return itemTemplateId;
    }

    /**
     * The remaining durability of the item
     */
    public @NonNegative int durability() {
        return durability;
    }

    public void setDurability(@NonNegative int durability) {
        this.durability = durability;
    }

    public @NonNegative int maxDurability() {
        return maxDurability;
    }
}
