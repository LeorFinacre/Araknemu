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

import fr.quatrevieux.araknemu.core.event.DefaultListenerAggregate;
import fr.quatrevieux.araknemu.core.event.Dispatcher;
import fr.quatrevieux.araknemu.core.event.ListenerAggregate;
import fr.quatrevieux.araknemu.data.living.entity.account.HouseChestItem;
import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.item.effect.ItemEffect;
import fr.quatrevieux.araknemu.game.item.inventory.Inventory;
import fr.quatrevieux.araknemu.game.item.inventory.SimpleItemStorage;
import fr.quatrevieux.araknemu.game.item.inventory.SimpleWallet;
import fr.quatrevieux.araknemu.game.item.inventory.StackableItemStorage;
import fr.quatrevieux.araknemu.game.item.inventory.Wallet;
import fr.quatrevieux.araknemu.game.item.inventory.exception.InventoryException;
import fr.quatrevieux.araknemu.game.item.inventory.exception.ItemNotFoundException;
import fr.quatrevieux.araknemu.game.player.inventory.slot.InventorySlots;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;
import org.checkerframework.common.value.qual.IntRange;
import org.checkerframework.dataflow.qual.Pure;

import java.util.Iterator;
import java.util.stream.Collectors;

/**
 * Items and kamas stored into a house chest
 * The inventory is loaded each time the chest is opened
 */
public final class ChestInventory implements Inventory<ChestEntry>, Dispatcher {
    private final ChestService service;
    private final GameChest chest;
    private final @NonNegative int maxItems;
    private final ListenerAggregate dispatcher = new DefaultListenerAggregate();
    private final Wallet wallet;

    private @MonotonicNonNull StackableItemStorage<ChestEntry> storage;

    public ChestInventory(ChestService service, GameChest chest, @NonNegative int maxItems) {
        this.service = service;
        this.chest = chest;
        this.maxItems = maxItems;

        wallet = new SimpleWallet(chest.storage(), dispatcher);
    }

    /**
     * The related chest
     */
    public GameChest chest() {
        return chest;
    }

    @Pure
    @Override
    public @NonNegative long kamas() {
        return wallet.kamas();
    }

    @Override
    public void addKamas(@Positive long quantity) {
        wallet.addKamas(quantity);
    }

    @Override
    public void removeKamas(@Positive long quantity) {
        wallet.removeKamas(quantity);
    }

    @Override
    public ChestEntry get(int id) throws ItemNotFoundException {
        return storage().get(id);
    }

    @Override
    public ChestEntry add(Item item, @Positive int quantity, @IntRange(from = -1, to = InventorySlots.SLOT_MAX) int position) throws InventoryException {
        checkCapacity(item);

        return storage().add(item, quantity, position);
    }

    @Override
    public ChestEntry delete(int id) throws InventoryException {
        return storage().delete(id);
    }

    @Override
    public Iterator<ChestEntry> iterator() {
        return storage().iterator();
    }

    @Override
    public void dispatch(Object event) {
        dispatcher.dispatch(event);
    }

    /**
     * Get the event dispatcher
     */
    public ListenerAggregate dispatcher() {
        return dispatcher;
    }

    /**
     * Check if the item can be stored into the chest
     * An item which can be stacked on a stored item is always accepted
     *
     * @throws InventoryException When the chest already contains the maximum number of different items
     */
    public void checkCapacity(Item item) throws InventoryException {
        final StackableItemStorage<ChestEntry> storage = storage();

        if (storage.find(item).isPresent()) {
            return;
        }

        int count = 0;

        for (ChestEntry ignored : storage) {
            ++count;
        }

        if (count >= maxItems) {
            throw new InventoryException("The chest is full");
        }
    }

    /**
     * Save the chest kamas
     */
    public void save() {
        service.save(chest);
    }

    /**
     * Get or load the item storage
     */
    private StackableItemStorage<ChestEntry> storage() {
        if (storage != null) {
            return storage;
        }

        return storage = new StackableItemStorage<>(new SimpleItemStorage<>(this, this::create, service.loadItems(this)));
    }

    /**
     * Create a new entry
     */
    private ChestEntry create(int id, Item item, @Positive int quantity, @IntRange(from = -1, to = InventorySlots.SLOT_MAX) int position) {
        return new ChestEntry(
            this,
            new HouseChestItem(
                chest.id(),
                chest.storage().serverId(),
                id,
                item.template().id(),
                item.effects().stream().map(ItemEffect::toTemplate).collect(Collectors.toList()),
                quantity
            ),
            item
        );
    }
}
