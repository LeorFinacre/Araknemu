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

package fr.quatrevieux.araknemu.game.exploration.exchange.event;

import fr.quatrevieux.araknemu.game.item.Item;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;

import java.util.Map;

/**
 * Items are bought by the player to a store (NPC store or merchant)
 * This event is dispatched to the player, after the transaction
 */
public final class StoreItemsBought {
    private final String seller;
    private final Map<Item, @Positive Integer> items;
    private final @NonNegative long price;

    /**
     * @param seller Description of the store (e.g. "npc 123")
     * @param items The items, with their quantity
     * @param price The total price, paid by the player
     */
    public StoreItemsBought(String seller, Map<Item, @Positive Integer> items, @NonNegative long price) {
        this.seller = seller;
        this.items = items;
        this.price = price;
    }

    public String seller() {
        return seller;
    }

    public Map<Item, @Positive Integer> items() {
        return items;
    }

    public @NonNegative long price() {
        return price;
    }
}
