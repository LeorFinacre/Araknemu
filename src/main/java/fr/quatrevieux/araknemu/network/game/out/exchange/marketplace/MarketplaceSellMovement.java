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

package fr.quatrevieux.araknemu.network.game.out.exchange.marketplace;

import fr.quatrevieux.araknemu.game.marketplace.MarketplaceListing;
import org.checkerframework.checker.index.qual.Positive;

import java.time.Instant;

/**
 * An item has been put on sale, or taken back, on the marketplace
 *
 * Format : EmK+[id]|[quantity]|[template id]|[effects]|[price]|[remaining hours] or EmK-[id]
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Exchange.as#L761
 */
public final class MarketplaceSellMovement {
    private final String data;

    private MarketplaceSellMovement(String data) {
        this.data = data;
    }

    @Override
    public String toString() {
        return "EmK" + data;
    }

    public static MarketplaceSellMovement added(MarketplaceListing listing, Instant now, @Positive int sellDuration) {
        return new MarketplaceSellMovement("+" + MarketplaceSellList.format(listing, now, sellDuration, '|'));
    }

    public static MarketplaceSellMovement removed(MarketplaceListing listing) {
        return new MarketplaceSellMovement("-" + listing.id());
    }
}
