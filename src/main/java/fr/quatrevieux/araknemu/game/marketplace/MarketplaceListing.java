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

package fr.quatrevieux.araknemu.game.marketplace;

import fr.quatrevieux.araknemu.data.living.entity.marketplace.MarketplaceItem;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.game.item.Item;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

/**
 * An item on sale on a marketplace
 */
public final class MarketplaceListing {
    private final MarketplaceItem entity;
    private final Item item;
    private final int lineId;

    public MarketplaceListing(MarketplaceItem entity, Item item, int lineId) {
        this.entity = entity;
        this.item = item;
        this.lineId = lineId;
    }

    public int id() {
        return entity.id();
    }

    public MarketplaceItem entity() {
        return entity;
    }

    public Item item() {
        return item;
    }

    /**
     * The id of the line of the listing : listings of the same item template with the same effects share the same line
     */
    public int lineId() {
        return lineId;
    }

    /**
     * The seller account id
     */
    public int accountId() {
        return entity.accountId();
    }

    public int templateId() {
        return entity.itemTemplateId();
    }

    public List<ItemTemplateEffectEntry> effects() {
        return entity.effects();
    }

    /**
     * The lot size
     */
    public @Positive int quantity() {
        return entity.quantity();
    }

    /**
     * The price of the whole lot
     */
    public @Positive long price() {
        return entity.price();
    }

    /**
     * Get the remaining sell time, in hours, rounded up
     *
     * @param now The current time
     * @param sellDuration The sell duration of the marketplace, in hours
     */
    public @NonNegative long remainingHours(Instant now, @Positive int sellDuration) {
        final long remainingMinutes = Duration.between(now, entity.listedAt().plus(Duration.ofHours(sellDuration))).toMinutes();

        return Math.max((remainingMinutes + 59) / 60, 0);
    }

    /**
     * Check if the sell duration is reached
     *
     * @param now The current time
     * @param sellDuration The sell duration of the marketplace, in hours
     */
    public boolean expired(Instant now, @Positive int sellDuration) {
        return !now.isBefore(entity.listedAt().plus(Duration.ofHours(sellDuration)));
    }
}
