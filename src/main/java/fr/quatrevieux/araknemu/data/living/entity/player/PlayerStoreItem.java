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

package fr.quatrevieux.araknemu.data.living.entity.player;

import fr.quatrevieux.araknemu.data.living.entity.Item;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import org.checkerframework.checker.index.qual.NonNegative;

import java.util.List;

/**
 * Item put on sale in the store of a player
 */
public final class PlayerStoreItem implements Item {
    private final int playerId;
    private final int entryId;
    private final int itemTemplateId;
    private final List<ItemTemplateEffectEntry> effects;
    private @NonNegative int quantity;
    private @NonNegative long price;

    public PlayerStoreItem(int playerId, int entryId, int itemTemplateId, List<ItemTemplateEffectEntry> effects, @NonNegative int quantity, @NonNegative long price) {
        this.playerId = playerId;
        this.entryId = entryId;
        this.itemTemplateId = itemTemplateId;
        this.effects = effects;
        this.quantity = quantity;
        this.price = price;
    }

    /**
     * The owner of the store
     */
    public int playerId() {
        return playerId;
    }

    @Override
    public int entryId() {
        return entryId;
    }

    @Override
    public int itemTemplateId() {
        return itemTemplateId;
    }

    @Override
    public List<ItemTemplateEffectEntry> effects() {
        return effects;
    }

    @Override
    public @NonNegative int quantity() {
        return quantity;
    }

    @Override
    public void setQuantity(@NonNegative int quantity) {
        this.quantity = quantity;
    }

    /**
     * The unit price of the item
     */
    public @NonNegative long price() {
        return price;
    }

    public void setPrice(@NonNegative long price) {
        this.price = price;
    }
}
