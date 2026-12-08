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

package fr.quatrevieux.araknemu.game.mount;

import fr.quatrevieux.araknemu.core.event.DefaultListenerAggregate;
import fr.quatrevieux.araknemu.core.event.Dispatcher;
import fr.quatrevieux.araknemu.core.event.ListenerAggregate;
import fr.quatrevieux.araknemu.data.living.entity.mount.MountItem;
import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.item.effect.ItemEffect;
import fr.quatrevieux.araknemu.game.item.inventory.Inventory;
import fr.quatrevieux.araknemu.game.item.inventory.SimpleItemStorage;
import fr.quatrevieux.araknemu.game.item.inventory.StackableItemStorage;
import fr.quatrevieux.araknemu.game.item.inventory.exception.InventoryException;
import fr.quatrevieux.araknemu.game.item.inventory.exception.ItemNotFoundException;
import fr.quatrevieux.araknemu.game.player.inventory.slot.InventorySlots;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;
import org.checkerframework.common.value.qual.IntRange;
import org.checkerframework.dataflow.qual.Pure;

import java.util.Collection;
import java.util.Iterator;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Items stored into the inventory of a mount
 * The weight of the items is limited by the mount pods. Kamas cannot be stored
 */
public final class MountInventory implements Inventory<MountInventoryEntry>, Dispatcher {
    private final GameMount mount;
    private final ListenerAggregate dispatcher = new DefaultListenerAggregate();
    private final Function<MountInventory, Collection<MountInventoryEntry>> loader;

    private @MonotonicNonNull StackableItemStorage<MountInventoryEntry> storage;

    /**
     * @param mount The mount
     * @param loader Load the stored items
     */
    public MountInventory(GameMount mount, Function<MountInventory, Collection<MountInventoryEntry>> loader) {
        this.mount = mount;
        this.loader = loader;
    }

    /**
     * The related mount
     */
    public GameMount mount() {
        return mount;
    }

    @Pure
    @Override
    public @NonNegative long kamas() {
        return 0;
    }

    @Override
    public void addKamas(@Positive long quantity) {
        throw new IllegalArgumentException("Kamas cannot be stored into a mount inventory");
    }

    @Override
    public void removeKamas(@Positive long quantity) {
        throw new IllegalArgumentException("Kamas cannot be stored into a mount inventory");
    }

    @Override
    public MountInventoryEntry get(int id) throws ItemNotFoundException {
        return storage().get(id);
    }

    @Override
    public MountInventoryEntry add(Item item, @Positive int quantity, @IntRange(from = -1, to = InventorySlots.SLOT_MAX) int position) throws InventoryException {
        checkCapacity(item, quantity);

        return storage().add(item, quantity, position);
    }

    @Override
    public MountInventoryEntry delete(int id) throws InventoryException {
        return storage().delete(id);
    }

    @Override
    public Iterator<MountInventoryEntry> iterator() {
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
     * Get the current weight of the stored items
     */
    public @NonNegative int weight() {
        int weight = 0;

        for (MountInventoryEntry entry : storage()) {
            weight += entry.item().template().weight() * entry.quantity();
        }

        return Math.max(weight, 0);
    }

    /**
     * Check if the items can be stored into the mount inventory
     *
     * @throws InventoryException When the mount cannot carry the items
     */
    public void checkCapacity(Item item, @Positive int quantity) throws InventoryException {
        if (weight() + item.template().weight() * quantity > mount.pods()) {
            throw new InventoryException("The mount inventory is full");
        }
    }

    /**
     * Get or load the item storage
     */
    private StackableItemStorage<MountInventoryEntry> storage() {
        if (storage != null) {
            return storage;
        }

        return storage = new StackableItemStorage<>(new SimpleItemStorage<>(this, this::create, loader.apply(this)));
    }

    /**
     * Create a new entry
     */
    private MountInventoryEntry create(int id, Item item, @Positive int quantity, @IntRange(from = -1, to = InventorySlots.SLOT_MAX) int position) {
        return new MountInventoryEntry(
            this,
            new MountItem(
                mount.id(),
                mount.entity().serverId(),
                id,
                item.template().id(),
                item.effects().stream().map(ItemEffect::toTemplate).collect(Collectors.toList()),
                quantity
            ),
            item
        );
    }
}
