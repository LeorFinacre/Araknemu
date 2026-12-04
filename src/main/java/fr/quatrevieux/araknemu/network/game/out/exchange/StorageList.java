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
 * Copyright (c) 2017-2019 Vincent Quatrevieux
 */

package fr.quatrevieux.araknemu.network.game.out.exchange;

import fr.quatrevieux.araknemu.game.item.inventory.Inventory;
import fr.quatrevieux.araknemu.game.item.inventory.ItemEntry;
import fr.quatrevieux.araknemu.network.game.out.object.ItemSerializer;

import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

/**
 * Send the current stored items and kamas of the storage
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Exchange.as#L1039
 */
public final class StorageList {
    private final Iterable<? extends ItemEntry> items;
    private final long kamas;

    public StorageList(Inventory<? extends ItemEntry> inventory) {
        this(inventory, inventory.kamas());
    }

    /**
     * @param items The stored items
     * @param kamas The stored kamas
     */
    public StorageList(Iterable<? extends ItemEntry> items, long kamas) {
        this.items = items;
        this.kamas = kamas;
    }

    @Override
    public String toString() {
        return "EL" +
            StreamSupport.stream(items.spliterator(), false)
                .map(ItemSerializer::new)
                .map(serializer -> "O" + serializer)
                .collect(Collectors.joining(";")) + ";" +
            "G" + kamas
        ;
    }
}
