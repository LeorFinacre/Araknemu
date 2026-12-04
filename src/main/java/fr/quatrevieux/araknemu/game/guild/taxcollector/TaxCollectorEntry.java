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

package fr.quatrevieux.araknemu.game.guild.taxcollector;

import fr.quatrevieux.araknemu.data.living.entity.guild.TaxCollectorItem;
import fr.quatrevieux.araknemu.game.item.Item;
import org.checkerframework.checker.index.qual.NonNegative;

/**
 * Item stored in the tax collector inventory
 */
public final class TaxCollectorEntry {
    private final TaxCollectorItem entity;
    private final Item item;

    public TaxCollectorEntry(TaxCollectorItem entity, Item item) {
        this.entity = entity;
        this.item = item;
    }

    /**
     * The entry id
     */
    public int id() {
        return entity.entryId();
    }

    public Item item() {
        return item;
    }

    public @NonNegative int quantity() {
        return entity.quantity();
    }

    TaxCollectorItem entity() {
        return entity;
    }
}
