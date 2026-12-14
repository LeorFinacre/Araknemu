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

package fr.quatrevieux.araknemu.game.marketplace.event;

import fr.quatrevieux.araknemu.game.marketplace.GameMarketplace;
import fr.quatrevieux.araknemu.game.marketplace.MarketplaceListing;
import org.checkerframework.checker.index.qual.NonNegative;

/**
 * An item is put on sale on a marketplace by the player
 * This event is dispatched to the player
 */
public final class MarketplaceItemAdded {
    private final GameMarketplace marketplace;
    private final MarketplaceListing listing;
    private final @NonNegative long tax;

    public MarketplaceItemAdded(GameMarketplace marketplace, MarketplaceListing listing, @NonNegative long tax) {
        this.marketplace = marketplace;
        this.listing = listing;
        this.tax = tax;
    }

    public GameMarketplace marketplace() {
        return marketplace;
    }

    public MarketplaceListing listing() {
        return listing;
    }

    /**
     * The tax paid by the seller
     */
    public @NonNegative long tax() {
        return tax;
    }
}
