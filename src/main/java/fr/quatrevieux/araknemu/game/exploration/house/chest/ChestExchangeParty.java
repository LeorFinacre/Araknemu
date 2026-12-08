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

import fr.quatrevieux.araknemu.core.event.ListenerAggregate;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.exchange.AbstractStorageExchangeParty;
import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.item.inventory.exception.InventoryException;
import org.checkerframework.checker.index.qual.Positive;

/**
 * Exchange party for store items into a house chest
 */
public final class ChestExchangeParty extends AbstractStorageExchangeParty<ChestEntry> {
    private final ExplorationPlayer player;
    private final ChestInventory inventory;

    public ChestExchangeParty(ExplorationPlayer player, ChestInventory inventory) {
        super(player, inventory);

        this.player = player;
        this.inventory = inventory;
    }

    @Override
    protected ListenerAggregate dispatcher() {
        return inventory.dispatcher();
    }

    @Override
    protected void close() {
        inventory.save();
        inventory.chest().release(player);
    }

    @Override
    protected void checkCapacity(Item item, @Positive int quantity) throws InventoryException {
        inventory.checkCapacity(item);
    }
}
