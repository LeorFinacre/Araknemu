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

package fr.quatrevieux.araknemu.data.living.entity.mount;

import fr.quatrevieux.araknemu.data.living.entity.Item;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import org.checkerframework.checker.index.qual.NonNegative;

import java.util.List;

/**
 * Item stored into the inventory of a mount
 */
public final class MountItem implements Item {
    private final int mountId;
    private final int serverId;
    private final int entryId;
    private final int itemTemplateId;
    private final List<ItemTemplateEffectEntry> effects;
    private @NonNegative int quantity;

    public MountItem(int mountId, int serverId, int entryId, int itemTemplateId, List<ItemTemplateEffectEntry> effects, @NonNegative int quantity) {
        this.mountId = mountId;
        this.serverId = serverId;
        this.entryId = entryId;
        this.itemTemplateId = itemTemplateId;
        this.effects = effects;
        this.quantity = quantity;
    }

    /**
     * The mount id
     * Part of the primary key
     *
     * @see Mount#id()
     */
    public int mountId() {
        return mountId;
    }

    /**
     * Part of the primary key
     *
     * @see Mount#serverId()
     */
    public int serverId() {
        return serverId;
    }

    @Override
    public int entryId() {
        return entryId;
    }

    @Override
    public int itemTemplateId() {
        return itemTemplateId;
    }

    @Override
    public List<ItemTemplateEffectEntry> effects() {
        return effects;
    }

    @Override
    public @NonNegative int quantity() {
        return quantity;
    }

    @Override
    public void setQuantity(@NonNegative int quantity) {
        this.quantity = quantity;
    }
}
