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

import fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException;
import fr.quatrevieux.araknemu.data.world.entity.environment.npc.MarketplaceBotPrice;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate;
import fr.quatrevieux.araknemu.data.world.repository.environment.npc.MarketplaceBotPriceRepository;
import fr.quatrevieux.araknemu.data.world.repository.job.CraftRecipeRepository;
import fr.quatrevieux.araknemu.data.world.repository.job.JobSkillRepository;
import fr.quatrevieux.araknemu.data.world.repository.monster.MonsterRewardItemRepository;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.activity.ActivityService;
import fr.quatrevieux.araknemu.game.activity.SimpleTask;
import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.item.type.AbstractEquipment;
import fr.quatrevieux.araknemu.game.PreloadableService;
import org.apache.logging.log4j.Logger;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Random;
import java.util.Set;

/**
 * Bot which puts resources and equipments on sale on the marketplaces, to simulate the offer of players on servers with a small population
 *
 * The bot keeps a minimal offer of item templates for each item type of each marketplace,
 * at a price around the reference price of the item, multiplied by its rarity (see {@link ItemRarity}) :
 * an item hard to obtain is more expensive, and the very rare resources are only sold by unit.
 * The bot never sells cheaper than the players, but its offer stays on the marketplace.
 * The kamas of the sales of the bot are destroyed, and its unsold items are removed when they expire.
 */
public final class MarketplaceBot implements PreloadableService {
    /**
     * The account id used for the listings of the bot
     */
    public static final int ACCOUNT_ID = 0;

    /**
     * Minimal rarity of the resources which are only sold by unit
     */
    public static final double UNIT_SALE_RARITY = 10;

    private final MarketplaceService service;
    private final MarketplaceBotPriceRepository priceRepository;
    private final ItemService itemService;
    private final GameConfiguration.MarketplaceBotConfiguration configuration;
    private final ActivityService activityService;
    private final MonsterRewardItemRepository dropRepository;
    private final JobSkillRepository skillRepository;
    private final CraftRecipeRepository recipeRepository;
    private final Random random = new Random();

    private @MonotonicNonNull Map<Integer, List<Candidate>> candidates;

    public MarketplaceBot(MarketplaceService service, MarketplaceBotPriceRepository priceRepository, ItemService itemService, GameConfiguration.MarketplaceBotConfiguration configuration, ActivityService activityService, MonsterRewardItemRepository dropRepository, JobSkillRepository skillRepository, CraftRecipeRepository recipeRepository) {
        this.service = service;
        this.priceRepository = priceRepository;
        this.itemService = itemService;
        this.configuration = configuration;
        this.activityService = activityService;
        this.dropRepository = dropRepository;
        this.skillRepository = skillRepository;
        this.recipeRepository = recipeRepository;
    }

    @Override
    public void preload(Logger logger) {
        if (!configuration.enabled()) {
            logger.info("Marketplace bot disabled");
            return;
        }

        logger.info("Loading marketplace bot items...");
        logger.info("{} items can be put on sale by the marketplace bot", candidates().values().stream().mapToInt(List::size).sum());

        final SimpleTask task = new SimpleTask(log -> refill(Instant.now())).setName("Marketplace bot");

        activityService.execute(new SimpleTask(log -> refill(Instant.now())).setDelay(Duration.ofSeconds(30)).setName("Marketplace bot (startup)"));
        activityService.periodic(task.setDelay(configuration.interval()));
    }

    @Override
    public String name() {
        return "marketplace.bot";
    }

    /**
     * Put items on sale on all the marketplaces, until the target offer is reached
     *
     * @param now The current time
     *
     * @return The number of created listings
     */
    public int refill(Instant now) {
        int count = 0;

        for (GameMarketplace marketplace : service.all()) {
            count += refill(marketplace, now);
        }

        return count;
    }

    /**
     * Fill the offer of one marketplace
     */
    private int refill(GameMarketplace marketplace, Instant now) {
        final int maxLevel = Math.min(marketplace.entity().maxLevel(), configuration.maxLevel());
        final Set<Integer> onSale = new HashSet<>();
        int count = 0;

        for (MarketplaceListing listing : marketplace.listings(ACCOUNT_ID)) {
            onSale.add(listing.templateId());
        }

        for (int type : marketplace.entity().itemTypes()) {
            final List<Candidate> available = new ArrayList<>();
            int missing = configuration.linesPerType();

            for (Candidate candidate : candidates().getOrDefault(type, Collections.emptyList())) {
                if (onSale.contains(candidate.template.id())) {
                    --missing;
                } else if (candidate.template.level() <= maxLevel) {
                    available.add(candidate);
                }
            }

            Collections.shuffle(available, random);

            for (int i = 0; i < missing && i < available.size(); ++i) {
                count += sell(marketplace, available.get(i), now);
            }
        }

        return count;
    }

    /**
     * Put lots of the item on sale
     * Equipments are sold by unit, with different characteristics
     * The very rare resources are sold by unit, with only one lot
     */
    private int sell(GameMarketplace marketplace, Candidate candidate, Instant now) {
        final List<Integer> lots = new ArrayList<>();
        final int lotsCount = configuration.lotsPerLine();

        if (candidate.equipment) {
            for (int i = 0; i < lotsCount; ++i) {
                lots.add(1);
            }
        } else if (candidate.rarity >= UNIT_SALE_RARITY) {
            lots.add(1);
        } else {
            for (int i = 1; GameMarketplace.lotSize(i) > 0; ++i) {
                lots.add(i);
            }

            Collections.shuffle(lots, random);
            lots.subList(Math.min(lotsCount, lots.size()), lots.size()).clear();
        }

        for (int index : lots) {
            final int quantity = GameMarketplace.lotSize(index);

            if (quantity <= 0) {
                continue;
            }

            marketplace.add(ACCOUNT_ID, itemService.create(candidate.template), quantity, price(marketplace, candidate, index, quantity), now);
        }

        return lots.size();
    }

    /**
     * Compute the price of a lot
     * The price varies around the reference price multiplied by the rarity of the item, the bigger lots are cheaper,
     * and the price is never lower than the cheapest lot of the players
     */
    private @Positive long price(GameMarketplace marketplace, Candidate candidate, int index, @Positive int quantity) {
        final double variation = configuration.priceVariation() * (random.nextDouble() * 2 - 1);
        final double price = candidate.price * candidate.rarity * configuration.priceRate() * (1 + variation) * quantity * Math.max(1 - configuration.bulkDiscount() * (index - 1), 0.1);

        long lotPrice = Math.max(round(price), (long) candidate.template.price() * quantity);

        for (MarketplaceListing listing : marketplace.all()) {
            if (listing.accountId() != ACCOUNT_ID && listing.templateId() == candidate.template.id() && listing.quantity() == quantity) {
                lotPrice = Math.max(lotPrice, listing.price());
            }
        }

        return Math.max(lotPrice, 1);
    }

    /**
     * Round the price like a player : keep 3 significant digits
     */
    private static long round(double price) {
        if (price < 1000) {
            return Math.round(price);
        }

        final double unit = Math.pow(10, Math.floor(Math.log10(price)) - 2);

        return Math.round(price / unit) * (long) unit;
    }

    /**
     * Load the items which can be put on sale, indexed by item type
     */
    private Map<Integer, List<Candidate>> candidates() {
        if (candidates != null) {
            return candidates;
        }

        final Map<Integer, List<Candidate>> loaded = new HashMap<>();
        final Set<Integer> excludedTypes = configuration.excludedTypes();
        final Set<Integer> excludedItems = configuration.excludedItems();
        final ItemRarity rarity = new ItemRarity(
            dropRepository,
            skillRepository,
            recipeRepository,
            configuration.rarityReferenceRate(),
            configuration.rarityExponent(),
            configuration.maxRarity()
        );

        for (MarketplaceBotPrice price : priceRepository.all()) {
            if (excludedItems.contains(price.itemTemplateId())) {
                continue;
            }

            final Item item;

            try {
                item = itemService.create(price.itemTemplateId());
            } catch (EntityNotFoundException | NoSuchElementException e) {
                // Unknown item, or item type not supported by the server
                continue;
            }

            final ItemTemplate template = item.template();
            final boolean equipment = item instanceof AbstractEquipment;

            if (excludedTypes.contains(template.type()) || template.level() > configuration.maxLevel() || (equipment && !configuration.equipments())) {
                continue;
            }

            loaded.computeIfAbsent(template.type(), type -> new ArrayList<>()).add(new Candidate(template, equipment, price.price(), rarity.get(template.id())));
        }

        return candidates = loaded;
    }

    private static final class Candidate {
        private final ItemTemplate template;
        private final boolean equipment;
        private final @Positive long price;
        private final double rarity;

        private Candidate(ItemTemplate template, boolean equipment, @Positive long price, double rarity) {
            this.template = template;
            this.equipment = equipment;
            this.price = price;
            this.rarity = rarity;
        }
    }
}
