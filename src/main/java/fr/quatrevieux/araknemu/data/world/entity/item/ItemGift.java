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

package fr.quatrevieux.araknemu.data.world.entity.item;

import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.dataflow.qual.Pure;

/**
 * An item which can be obtained by opening a gift (ex: the "Cadeau de Nowel")
 */
public final class ItemGift {
    private final int giftId;
    private final int itemTemplateId;
    private final @Positive int weight;

    /**
     * @param giftId The item template id of the gift
     * @param itemTemplateId The item template id of the obtained item
     * @param weight The weight of the item in the draw : the chance to obtain it is its weight divided by the sum of the weights of the gift
     */
    public ItemGift(int giftId, int itemTemplateId, @Positive int weight) {
        this.giftId = giftId;
        this.itemTemplateId = itemTemplateId;
        this.weight = weight;
    }

    /**
     * The item template id of the gift
     */
    @Pure
    public int giftId() {
        return giftId;
    }

    /**
     * The item template id of the obtained item
     */
    @Pure
    public int itemTemplateId() {
        return itemTemplateId;
    }

    /**
     * The weight of the item in the draw
     */
    @Pure
    public @Positive int weight() {
        return weight;
    }
}
