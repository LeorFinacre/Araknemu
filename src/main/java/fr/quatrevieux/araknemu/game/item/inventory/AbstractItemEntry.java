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

package fr.quatrevieux.araknemu.game.item.inventory;

import fr.quatrevieux.araknemu.core.event.Dispatcher;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.item.effect.DisplayEffect;
import fr.quatrevieux.araknemu.game.item.effect.ItemEffect;
import fr.quatrevieux.araknemu.game.item.inventory.event.ObjectQuantityChanged;
import fr.quatrevieux.araknemu.game.item.inventory.exception.InventoryException;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.dataflow.qual.Pure;

import java.util.ArrayList;
import java.util.List;

/**
 * Base implementation for inventory item entry
 */
public abstract class AbstractItemEntry implements ItemEntry {
    private final ItemStorage storage;
    private final fr.quatrevieux.araknemu.data.living.entity.Item entity;
    private Item item;
    private final Dispatcher dispatcher;

    public AbstractItemEntry(ItemStorage<? extends AbstractItemEntry> storage, fr.quatrevieux.araknemu.data.living.entity.Item entity, Item item, Dispatcher dispatcher) {
        this.storage = storage;
        this.entity = entity;
        this.item = item;
        this.dispatcher = dispatcher;
    }

    @Pure
    @Override
    public final int id() {
        return entity.entryId();
    }

    @Pure
    @Override
    public final Item item() {
        return item;
    }

    @Pure
    @Override
    public final @NonNegative int quantity() {
        return entity.quantity();
    }

    @Override
    public final void add(@Positive int quantity) {
        if (quantity <= 0) {
            throw new InventoryException("Invalid quantity given");
        }

        changeQuantity(quantity() + quantity);
    }

    @SuppressWarnings("unchecked")
    @Override
    public final void remove(@Positive int quantity) throws InventoryException {
        final int newQuantity = quantity() - quantity;

        if (newQuantity < 0) {
            throw new InventoryException("Invalid quantity given");
        }

        if (newQuantity == 0) {
            entity.setQuantity(0);
            storage.delete(this);
            return;
        }

        changeQuantity(newQuantity);
    }

    /**
     * {@inheritDoc}
     *
     * The effects only displayed by the client (like the characteristic of a rune) come from the item template :
     * they are added when they are missing from the stored effects (items stored before, or stacked on them)
     */
    @Pure
    @Override
    public final List<ItemTemplateEffectEntry> effects() {
        final List<ItemTemplateEffectEntry> stored = entity.effects();
        List<ItemTemplateEffectEntry> effects = null;

        for (ItemEffect effect : item.effects()) {
            if (!(effect instanceof DisplayEffect) || contains(stored, effect)) {
                continue;
            }

            if (effects == null) {
                effects = new ArrayList<>();
            }

            effects.add(effect.toTemplate());
        }

        if (effects == null) {
            return stored;
        }

        effects.addAll(stored);

        return effects;
    }

    @Pure
    @Override
    public final int templateId() {
        return entity.itemTemplateId();
    }

    /**
     * Replace the item of the entry (ex: the effects of the item has been changed)
     * The implementation must also update the effects of the stored entity
     */
    protected final void replaceItem(Item item) {
        this.item = item;
    }

    private static boolean contains(List<ItemTemplateEffectEntry> effects, ItemEffect effect) {
        for (ItemTemplateEffectEntry entry : effects) {
            if (entry.effect() == effect.effect()) {
                return true;
            }
        }

        return false;
    }

    private void changeQuantity(@Positive int quantity) {
        entity.setQuantity(quantity);
        dispatcher.dispatch(new ObjectQuantityChanged(this));
    }
}
