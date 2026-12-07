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

import org.checkerframework.checker.index.qual.Positive;

/**
 * Reference unit price of an item put on sale by the marketplace bot
 * Only the items with a reference price can be put on sale by the bot
 */
public final class MarketplaceBotPrice {
    private final int itemTemplateId;
    private final @Positive long price;

    public MarketplaceBotPrice(int itemTemplateId, @Positive long price) {
        this.itemTemplateId = itemTemplateId;
        this.price = price;
    }

    /**
     * The item template id
     */
    public int itemTemplateId() {
        return itemTemplateId;
    }

    /**
     * The unit price, in kamas
     */
    public @Positive long price() {
        return price;
    }
}
