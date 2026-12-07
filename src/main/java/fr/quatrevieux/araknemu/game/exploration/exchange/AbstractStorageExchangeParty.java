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

package fr.quatrevieux.araknemu.game.exploration.exchange;

import fr.quatrevieux.araknemu.core.event.ListenerAggregate;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.ExchangeDialog;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.ExchangeInteraction;
import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.item.inventory.Inventory;
import fr.quatrevieux.araknemu.game.item.inventory.ItemEntry;
import fr.quatrevieux.araknemu.game.item.inventory.exception.InventoryException;
import fr.quatrevieux.araknemu.game.listener.player.exchange.SendStoragePackets;
import fr.quatrevieux.araknemu.game.world.creature.Creature;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeLeaved;
import fr.quatrevieux.araknemu.network.game.out.exchange.StorageList;
import fr.quatrevieux.araknemu.network.game.out.exchange.movement.storage.StorageMovementError;
import fr.quatrevieux.araknemu.util.Asserter;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Base exchange party for move items and kamas between the player inventory and a storage (bank, chest...)
 * The storage UI is opened on the client (exchange type 5)
 *
 * @param <E> The storage entry type
 */
public abstract class AbstractStorageExchangeParty<E extends ItemEntry> implements ExchangeParty {
    private final ExplorationPlayer player;
    private final Inventory<E> storage;

    protected AbstractStorageExchangeParty(ExplorationPlayer player, Inventory<E> storage) {
        this.player = player;
        this.storage = storage;
    }

    @Override
    public ExchangeType type() {
        return ExchangeType.BANK;
    }

    @Override
    public final Creature actor() {
        return player;
    }

    @Override
    public final @Nullable Creature target() {
        // Storage do not have target
        return null;
    }

    @Override
    public final ExchangeInteraction dialog() {
        return new ExchangeDialog(this);
    }

    @Override
    public final void initialize() {
        dispatcher().register(new SendStoragePackets(this));
        send(new StorageList(storage));
    }

    @Override
    public final void leave() {
        close();
        player.interactions().remove();
        send(ExchangeLeaved.accepted());
    }

    @Override
    public final void toggleAccept() {
        throw new UnsupportedOperationException();
    }

    @Override
    public final void kamas(long quantity) {
        if (quantity == 0) {
            send(new StorageMovementError());
            return;
        }

        try {
            if (quantity > 0) {
                addKamasToStorage(quantity);
            } else {
                removeKamasFromStorage(Asserter.castPositive(-quantity));
            }
        } catch (IllegalArgumentException e) {
            send(new StorageMovementError());
        }
    }

    @Override
    public final void item(int itemEntryId, int quantity) {
        if (quantity == 0) {
            send(new StorageMovementError());
            return;
        }

        try {
            if (quantity > 0) {
                addItemToStorage(player.inventory().get(itemEntryId), quantity);
            } else {
                removeItemFromStorage(storage.get(itemEntryId), Asserter.castPositive(-quantity));
            }
        } catch (InventoryException e) {
            send(new StorageMovementError());
        }
    }

    @Override
    public final void send(Object packet) {
        player.send(packet);
    }

    /**
     * Get the dispatcher of the storage, used to send the storage changes to the player
     */
    protected abstract ListenerAggregate dispatcher();

    /**
     * Save and release the storage when the exchange is left
     */
    protected abstract void close();

    /**
     * Check if the item can be added to the storage, before removing it from the player inventory
     * Does nothing by default: the storage has no capacity limit
     *
     * @param item The item to add
     *
     * @throws InventoryException When the item cannot be added
     */
    protected void checkCapacity(Item item, @Positive int quantity) throws InventoryException {
        // No limit by default
    }

    /**
     * Remove kamas from inventory and put into the storage
     */
    private void addKamasToStorage(@NonNegative long quantity) {
        final long actualQuantity = Math.min(quantity, player.inventory().kamas());

        if (actualQuantity > 0) {
            player.inventory().removeKamas(actualQuantity);
            storage.addKamas(actualQuantity);
        }
    }

    /**
     * Retrieve kamas from the storage, and add into inventory
     */
    private void removeKamasFromStorage(@NonNegative long quantity) {
        final long actualQuantity = Math.min(quantity, storage.kamas());

        if (actualQuantity > 0) {
            storage.removeKamas(actualQuantity);
            player.inventory().addKamas(actualQuantity);
        }
    }

    /**
     * Add an inventory item to the storage
     *
     * @param entry The player's inventory item
     * @param quantity The quantity to add
     */
    private void addItemToStorage(ItemEntry entry, @Positive int quantity) {
        if (!entry.isDefaultPosition()) {
            throw new InventoryException("The item should be in default position");
        }

        final int actualQuantity = Math.min(entry.quantity(), quantity);

        if (actualQuantity > 0) {
            checkCapacity(entry.item(), actualQuantity);
            entry.remove(actualQuantity);
            storage.add(entry.item(), actualQuantity);
        }
    }

    /**
     * Remove an item from the storage and add into player's inventory
     *
     * @param entry The stored item to move
     * @param quantity The quantity to move
     */
    private void removeItemFromStorage(ItemEntry entry, @Positive int quantity) {
        final int actualQuantity = Math.min(entry.quantity(), quantity);

        if (actualQuantity > 0) {
            entry.remove(actualQuantity);
            player.inventory().add(entry.item(), actualQuantity);
        }
    }
}
