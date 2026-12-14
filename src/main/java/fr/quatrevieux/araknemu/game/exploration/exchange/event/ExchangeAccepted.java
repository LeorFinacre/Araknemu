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
 * An exchange with a player or a NPC is accepted and processed
 * This event is dispatched to the player, after the items and kamas are exchanged
 */
public final class ExchangeAccepted {
    private final String partner;
    private final Map<Item, @Positive Integer> givenItems;
    private final @NonNegative long givenKamas;
    private final Map<Item, @Positive Integer> receivedItems;
    private final @NonNegative long receivedKamas;

    /**
     * @param partner Description of the other party of the exchange
     * @param givenItems Items given by the player, with their quantity
     * @param givenKamas Kamas given by the player
     * @param receivedItems Items received by the player, with their quantity
     * @param receivedKamas Kamas received by the player
     */
    public ExchangeAccepted(String partner, Map<Item, @Positive Integer> givenItems, @NonNegative long givenKamas, Map<Item, @Positive Integer> receivedItems, @NonNegative long receivedKamas) {
        this.partner = partner;
        this.givenItems = givenItems;
        this.givenKamas = givenKamas;
        this.receivedItems = receivedItems;
        this.receivedKamas = receivedKamas;
    }

    /**
     * Description of the other party of the exchange (e.g. "player Bob (1)", or "npc 123")
     */
    public String partner() {
        return partner;
    }

    public Map<Item, @Positive Integer> givenItems() {
        return givenItems;
    }

    public @NonNegative long givenKamas() {
        return givenKamas;
    }

    public Map<Item, @Positive Integer> receivedItems() {
        return receivedItems;
    }

    public @NonNegative long receivedKamas() {
        return receivedKamas;
    }
}
