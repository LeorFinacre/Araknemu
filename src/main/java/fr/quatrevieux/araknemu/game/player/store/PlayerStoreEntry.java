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
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.item.inventory.ItemEntry;
import fr.quatrevieux.araknemu.game.item.inventory.exception.InventoryException;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.common.value.qual.IntVal;

import java.util.List;

/**
 * Item put on sale in a player store
 */
public final class PlayerStoreEntry implements ItemEntry {
    private final PlayerStore store;
    private final PlayerStoreItem entity;
    private final Item item;

    PlayerStoreEntry(PlayerStore store, PlayerStoreItem entity, Item item) {
        this.store = store;
        this.entity = entity;
        this.item = item;
    }

    @Override
    public int id() {
        return entity.entryId();
    }

    @Override
    public @IntVal(DEFAULT_POSITION) int position() {
        return DEFAULT_POSITION;
    }

    @Override
    public Item item() {
        return item;
    }

    @Override
    public @NonNegative int quantity() {
        return entity.quantity();
    }

    /**
     * The unit price of the item
     */
    public @NonNegative long price() {
        return entity.price();
    }

    @Override
    public void add(@Positive int quantity) {
        if (quantity <= 0) {
            throw new InventoryException("Invalid quantity given");
        }

        store.changeQuantity(this, quantity() + quantity);
    }

    @Override
    public void remove(@Positive int quantity) throws InventoryException {
        final int newQuantity = quantity() - quantity;

        if (quantity <= 0 || newQuantity < 0) {
            throw new InventoryException("Invalid quantity given");
        }

        store.changeQuantity(this, newQuantity);
    }

    @Override
    public List<ItemTemplateEffectEntry> effects() {
        return entity.effects();
    }

    @Override
    public int templateId() {
        return entity.itemTemplateId();
    }

    PlayerStoreItem entity() {
        return entity;
    }
}
