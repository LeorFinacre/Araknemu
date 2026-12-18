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

import fr.quatrevieux.araknemu.data.transformer.Transformer;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.data.world.transformer.ItemEffectsTransformer;
import fr.quatrevieux.araknemu.game.marketplace.MarketplaceListing;
import org.checkerframework.checker.index.qual.Positive;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * List the items put on sale by the account on the marketplace
 *
 * Format : EL[id];[quantity];[template id];[effects];[price];[remaining hours]|...
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Exchange.as#L1039
 */
public final class MarketplaceSellList {
    static final Transformer<List<ItemTemplateEffectEntry>> EFFECTS_TRANSFORMER = new ItemEffectsTransformer();

    private final Collection<MarketplaceListing> listings;
    private final Instant now;
    private final @Positive int sellDuration;

    public MarketplaceSellList(Collection<MarketplaceListing> listings, Instant now, @Positive int sellDuration) {
        this.listings = listings;
        this.now = now;
        this.sellDuration = sellDuration;
    }

    @Override
    public String toString() {
        return "EL" + listings.stream().map(listing -> format(listing, now, sellDuration, ';')).collect(Collectors.joining("|"));
    }

    static String format(MarketplaceListing listing, Instant now, @Positive int sellDuration, char separator) {
        return listing.id() + String.valueOf(separator)
            + listing.quantity() + separator
            + listing.templateId() + separator
            + EFFECTS_TRANSFORMER.serialize(listing.effects()) + separator
            + listing.price() + separator
            + listing.remainingHours(now, sellDuration)
        ;
    }
}
