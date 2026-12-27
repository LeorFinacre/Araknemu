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

import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.living.entity.marketplace.MarketplaceItem;
import fr.quatrevieux.araknemu.data.living.repository.marketplace.MarketplaceItemRepository;
import fr.quatrevieux.araknemu.data.transformer.Transformer;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.data.world.entity.environment.npc.Marketplace;
import fr.quatrevieux.araknemu.game.conquest.ConquestService;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.area.ExplorationSubArea;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.item.Item;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * A marketplace, with its items on sale
 */
public final class GameMarketplace {
    /**
     * The tax rate, in percent, on the marketplaces of the city of the seller alignment
     *
     * @see GameMarketplace#taxRate(ExplorationPlayer)
     */
    public static final double ALIGNED_CITY_TAX = 1;

    /**
     * The lot sizes, indexed from 1 by the client
     */
    private static final @Positive int[] LOT_SIZES = new int[] {1, 10, 100};

    private final Marketplace entity;
    private final int serverId;
    private final MarketplaceItemRepository repository;
    private final Transformer<List<ItemTemplateEffectEntry>> effectsTransformer;

    private final List<MarketplaceListing> listings = new ArrayList<>();
    private final Map<String, Integer> lineIds = new HashMap<>();
    private int lastLineId = 0;

    public GameMarketplace(Marketplace entity, int serverId, MarketplaceItemRepository repository, Transformer<List<ItemTemplateEffectEntry>> effectsTransformer) {
        this.entity = entity;
        this.serverId = serverId;
        this.repository = repository;
        this.effectsTransformer = effectsTransformer;
    }

    public Marketplace entity() {
        return entity;
    }

    /**
     * The marketplace id, which is the id of the npc template holding the marketplace
     */
    public int id() {
        return entity.npcTemplateId();
    }

    /**
     * Get the lot size from its client index (starting at 1)
     *
     * @return The lot size, or 0 if the index is invalid
     */
    public static @NonNegative int lotSize(int index) {
        if (index < 1 || index > LOT_SIZES.length) {
            return 0;
        }

        return LOT_SIZES[index - 1];
    }

    /**
     * Get the lot sizes, separated by comma, in the client format
     */
    public static String lotSizes() {
        final StringBuilder sb = new StringBuilder();

        for (int size : LOT_SIZES) {
            if (sb.length() > 0) {
                sb.append(',');
            }

            sb.append(size);
        }

        return sb.toString();
    }

    /**
     * Check if the item can be sold on this marketplace (type and level)
     */
    public boolean accepts(Item item) {
        if (item.template().level() > entity.maxLevel()) {
            return false;
        }

        for (int type : entity.itemTypes()) {
            if (type == item.template().type()) {
                return true;
            }
        }

        return false;
    }

    /**
     * Compute the tax to pay to put an item on sale
     * The tax is at least 1 kama, unless the marketplace has no tax
     *
     * @param price The price of the lot
     */
    public @NonNegative long tax(@Positive long price) {
        return tax(price, entity.tax());
    }

    /**
     * Compute the tax to pay to put an item on sale, with the given tax rate
     * The tax is at least 1 kama, unless the rate is zero
     *
     * @param price The price of the lot
     * @param rate The tax rate, in percent
     *
     * @see GameMarketplace#taxRate(ExplorationPlayer) for the tax rate of a seller
     */
    public @NonNegative long tax(@Positive long price, double rate) {
        if (rate <= 0) {
            return 0;
        }

        return Math.max(1, Math.round(price * rate / 100));
    }

    /**
     * The tax rate, in percent, paid by the seller to put an item on sale
     *
     * As an advantage of the alignment, the tax is reduced to 1% on the marketplaces of the city of the seller alignment
     * (Bonta or Brakmar), i.e. a not conquerable subarea of the alignment of the seller.
     * Otherwise, the tax of the marketplace is used.
     *
     * @param seller The seller, on the map of the marketplace
     */
    public double taxRate(ExplorationPlayer seller) {
        final ExplorationMap map = seller.map();

        return map != null ? taxRate(map.subArea(), seller.player().properties().alignment().side()) : entity.tax();
    }

    /**
     * The tax rate, in percent, for a seller of the given alignment, on a marketplace of the given subarea
     *
     * @param subArea The subarea of the marketplace
     * @param side The alignment of the seller
     *
     * @see GameMarketplace#taxRate(ExplorationPlayer)
     */
    public double taxRate(ExplorationSubArea subArea, Alignment side) {
        final double tax = entity.tax();

        if (tax > ALIGNED_CITY_TAX && ConquestService.canConquer(side) && !subArea.conquestable() && subArea.alignment() == side) {
            return ALIGNED_CITY_TAX;
        }

        return tax;
    }

    /**
     * Get the items on sale of the given account
     */
    public synchronized List<MarketplaceListing> listings(int accountId) {
        return listings.stream().filter(listing -> listing.accountId() == accountId).collect(Collectors.toList());
    }

    /**
     * Get an item on sale of the given account
     *
     * @return The listing, or null if not found
     */
    public synchronized @Nullable MarketplaceListing listing(int accountId, int listingId) {
        for (MarketplaceListing listing : listings) {
            if (listing.id() == listingId && listing.accountId() == accountId) {
                return listing;
            }
        }

        return null;
    }

    /**
     * Check if the account can put one more item on sale
     */
    public synchronized boolean canSell(int accountId) {
        return listings.stream().filter(listing -> listing.accountId() == accountId).count() < entity.maxItems();
    }

    /**
     * Put an item on sale
     *
     * @param accountId The seller account
     * @param item The item to sell
     * @param quantity The lot size
     * @param price The price of the lot
     * @param now The current time
     *
     * @return The created listing
     */
    public synchronized MarketplaceListing add(int accountId, Item item, @Positive int quantity, @Positive long price, Instant now) {
        final List<ItemTemplateEffectEntry> effects = item.effects().stream()
            .map(effect -> effect.toTemplate())
            .collect(Collectors.toList())
        ;

        return load(repository.add(new MarketplaceItem(id(), accountId, serverId, item.template().id(), effects, quantity, price, now)), item);
    }

    /**
     * Add a listing loaded from the database
     */
    public synchronized MarketplaceListing load(MarketplaceItem entity, Item item) {
        final MarketplaceListing listing = new MarketplaceListing(entity, item, lineId(entity));

        listings.add(listing);

        return listing;
    }

    /**
     * Remove a listing from the marketplace
     * The entity is not modified
     *
     * @return false if the listing is no longer on sale
     */
    public synchronized boolean remove(MarketplaceListing listing) {
        return listings.remove(listing);
    }

    /**
     * Get the item templates on sale for the given item type
     */
    public synchronized Collection<Integer> templates(int type) {
        final Set<Integer> templates = new LinkedHashSet<>();

        for (MarketplaceListing listing : listings) {
            if (listing.item().template().type() == type) {
                templates.add(listing.templateId());
            }
        }

        return templates;
    }

    /**
     * Check if the item template is on sale
     */
    public synchronized boolean has(int templateId) {
        return listings.stream().anyMatch(listing -> listing.templateId() == templateId);
    }

    /**
     * Get the lines of the given item template
     */
    public synchronized List<Line> lines(int templateId) {
        final Map<Integer, Line> lines = new LinkedHashMap<>();

        for (MarketplaceListing listing : listings) {
            if (listing.templateId() == templateId) {
                lines.computeIfAbsent(listing.lineId(), id -> new Line(id, listing)).add(listing);
            }
        }

        return new ArrayList<>(lines.values());
    }

    /**
     * Get a line by its id
     *
     * @return The line, or null if there is no more item on sale on this line
     */
    public synchronized @Nullable Line line(int lineId) {
        Line line = null;

        for (MarketplaceListing listing : listings) {
            if (listing.lineId() == lineId) {
                if (line == null) {
                    line = new Line(lineId, listing);
                }

                line.add(listing);
            }
        }

        return line;
    }

    /**
     * Get the cheapest listing of a line, for the given lot size
     */
    public synchronized @Nullable MarketplaceListing cheapest(int lineId, @Positive int quantity) {
        MarketplaceListing cheapest = null;

        for (MarketplaceListing listing : listings) {
            if (listing.lineId() == lineId && listing.quantity() == quantity && (cheapest == null || listing.price() < cheapest.price())) {
                cheapest = listing;
            }
        }

        return cheapest;
    }

    /**
     * Get the listings which have reached the sell duration
     */
    public synchronized List<MarketplaceListing> expired(Instant now) {
        return listings.stream()
            .filter(listing -> listing.expired(now, entity.sellDuration()))
            .collect(Collectors.toList())
        ;
    }

    /**
     * Get all the listings
     */
    public synchronized List<MarketplaceListing> all() {
        return Collections.unmodifiableList(new ArrayList<>(listings));
    }

    private int lineId(MarketplaceItem item) {
        final String key = item.itemTemplateId() + "|" + effectsTransformer.serialize(item.effects());
        final Integer lineId = lineIds.get(key);

        if (lineId != null) {
            return lineId;
        }

        final int newLineId = ++lastLineId;

        lineIds.put(key, newLineId);

        return newLineId;
    }

    /**
     * A line of the marketplace : the items with the same template and effects
     * The cheapest price is given for each lot size
     */
    public static final class Line {
        private final int id;
        private final int templateId;
        private final List<ItemTemplateEffectEntry> effects;
        private final @NonNegative long[] prices = new long[LOT_SIZES.length];

        private Line(int id, MarketplaceListing listing) {
            this.id = id;
            this.templateId = listing.templateId();
            this.effects = listing.effects();
        }

        public int id() {
            return id;
        }

        public int templateId() {
            return templateId;
        }

        public List<ItemTemplateEffectEntry> effects() {
            return effects;
        }

        /**
         * The cheapest price of each lot size, or 0 if there is no lot of this size
         */
        public @NonNegative long[] prices() {
            return prices;
        }

        private void add(MarketplaceListing listing) {
            for (int i = 0; i < LOT_SIZES.length && i < prices.length; ++i) {
                if (LOT_SIZES[i] == listing.quantity() && (prices[i] == 0 || listing.price() < prices[i])) {
                    prices[i] = listing.price();
                }
            }
        }
    }
}
