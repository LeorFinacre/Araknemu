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

package fr.quatrevieux.araknemu.data.world.entity.environment.npc;

import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;

/**
 * A marketplace ("hotel de vente"), held by a npc
 * Players put items on sale, and buy the items of the other players, for the item types handled by the marketplace
 */
public final class Marketplace {
    private final int npcTemplateId;
    private final int[] itemTypes;
    private final double tax;
    private final @Positive int maxLevel;
    private final @NonNegative int maxItems;
    private final @Positive int sellDuration;

    public Marketplace(int npcTemplateId, int[] itemTypes, double tax, @Positive int maxLevel, @NonNegative int maxItems, @Positive int sellDuration) {
        this.npcTemplateId = npcTemplateId;
        this.itemTypes = itemTypes;
        this.tax = tax;
        this.maxLevel = maxLevel;
        this.maxItems = maxItems;
        this.sellDuration = sellDuration;
    }

    /**
     * The npc template which holds the marketplace
     * It is also the marketplace id
     */
    public int npcTemplateId() {
        return npcTemplateId;
    }

    /**
     * The item types (categories) which can be sold on the marketplace
     */
    public int[] itemTypes() {
        return itemTypes;
    }

    /**
     * The tax, in percent of the price, paid by the seller when the item is put on sale
     */
    public double tax() {
        return tax;
    }

    /**
     * The maximum level of the items which can be sold
     */
    public @Positive int maxLevel() {
        return maxLevel;
    }

    /**
     * The maximum number of items an account can put on sale on the marketplace
     */
    public @NonNegative int maxItems() {
        return maxItems;
    }

    /**
     * The sell duration, in hours
     * When the duration is reached, the unsold item is moved to the bank of the seller
     */
    public @Positive int sellDuration() {
        return sellDuration;
    }
}
