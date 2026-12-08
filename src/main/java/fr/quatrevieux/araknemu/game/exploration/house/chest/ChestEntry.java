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

package fr.quatrevieux.araknemu.game.exploration.house.chest;

import fr.quatrevieux.araknemu.data.living.entity.account.HouseChestItem;
import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.item.inventory.AbstractItemEntry;
import org.checkerframework.common.value.qual.IntVal;

/**
 * Item stored into a house chest
 */
public final class ChestEntry extends AbstractItemEntry {
    private final HouseChestItem entity;

    public ChestEntry(ChestInventory inventory, HouseChestItem entity, Item item) {
        super(inventory, entity, item, inventory);

        this.entity = entity;
    }

    @Override
    public @IntVal(DEFAULT_POSITION) int position() {
        return DEFAULT_POSITION;
    }

    /**
     * Get the database entity
     */
    public HouseChestItem entity() {
        return entity;
    }
}
