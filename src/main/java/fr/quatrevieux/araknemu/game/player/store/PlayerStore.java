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

package fr.quatrevieux.araknemu.game.player.store;

import fr.quatrevieux.araknemu.data.living.entity.player.PlayerStoreItem;
import fr.quatrevieux.araknemu.data.living.repository.player.PlayerStoreItemRepository;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.game.item.Item;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Store of a player : list of items put on sale, with their unit price
 * All changes are directly saved into the database
 */
public final class PlayerStore {
    private final int playerId;
    private final PlayerStoreItemRepository repository;
    private final List<PlayerStoreEntry> entries = new ArrayList<>();

    PlayerStore(int playerId, PlayerStoreItemRepository repository) {
        this.playerId = playerId;
        this.repository = repository;
    }

    /**
     * The owner of the store
     */
    public int playerId() {
        return playerId;
    }

    /**
     * Get all items of the store
     */
    public synchronized List<PlayerStoreEntry> entries() {
        return Collections.unmodifiableList(new ArrayList<>(entries));
    }

    /**
     * Get a store entry by its id
     *
     * @return The entry, or null if not found
     */
    public synchronized @Nullable PlayerStoreEntry get(int id) {
        for (PlayerStoreEntry entry : entries) {
            if (entry.id() == id) {
                return entry;
            }
        }

        return null;
    }

    /**
     * Check if the store has no items
     */
    public synchronized boolean isEmpty() {
        return entries.isEmpty();
    }

    /**
     * Get the number of entries in the store
     */
    public synchronized int size() {
        return entries.size();
    }

    /**
     * Compute the price of all items of the store
     */
    public synchronized @NonNegative long totalPrice() {
        long total = 0;

        for (PlayerStoreEntry entry : entries) {
            total += entry.price() * entry.quantity();
        }

        return total;
    }

    /**
     * Put an item on sale
     * If the same item is already in the store, the quantity is added and the price is changed
     *
     * @param item The item
     * @param quantity The quantity
     * @param price The unit price
     *
     * @return The store entry
     */
    public synchronized PlayerStoreEntry add(Item item, @Positive int quantity, @NonNegative long price) {
        for (PlayerStoreEntry entry : entries) {
            if (entry.item().equals(item)) {
                entry.entity().setQuantity(entry.quantity() + quantity);
                entry.entity().setPrice(price);
                repository.update(entry.entity());

                return entry;
            }
        }

        final List<ItemTemplateEffectEntry> effects = item.effects().stream()
            .map(effect -> effect.toTemplate())
            .collect(Collectors.toList())
        ;

        final PlayerStoreItem entity = repository.add(new PlayerStoreItem(playerId, nextId(), item.template().id(), effects, quantity, price));
        final PlayerStoreEntry entry = new PlayerStoreEntry(this, entity, item);

        entries.add(entry);

        return entry;
    }

    /**
     * Change the unit price of an item
     */
    public synchronized void setPrice(PlayerStoreEntry entry, @NonNegative long price) {
        entry.entity().setPrice(price);
        repository.update(entry.entity());
    }

    /**
     * Change the quantity of an entry, and remove it if the quantity is zero
     */
    synchronized void changeQuantity(PlayerStoreEntry entry, @NonNegative int quantity) {
        entry.entity().setQuantity(quantity);

        if (quantity == 0) {
            entries.remove(entry);
            repository.delete(entry.entity());
        } else {
            repository.update(entry.entity());
        }
    }

    /**
     * Load an entry from the database
     */
    void load(PlayerStoreItem entity, Item item) {
        entries.add(new PlayerStoreEntry(this, entity, item));
    }

    private int nextId() {
        int max = 0;

        for (PlayerStoreEntry entry : entries) {
            max = Math.max(max, entry.id());
        }

        return max + 1;
    }
}
