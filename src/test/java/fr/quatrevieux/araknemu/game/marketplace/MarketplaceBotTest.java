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

import fr.quatrevieux.araknemu.data.living.entity.account.Account;
import fr.quatrevieux.araknemu.data.living.entity.account.AccountBank;
import fr.quatrevieux.araknemu.data.living.repository.marketplace.MarketplaceItemRepository;
import fr.quatrevieux.araknemu.data.world.entity.environment.npc.Marketplace;
import fr.quatrevieux.araknemu.data.world.entity.job.CraftRecipe;
import fr.quatrevieux.araknemu.data.world.entity.job.JobSkill;
import fr.quatrevieux.araknemu.data.world.entity.monster.MonsterRewardItem;
import fr.quatrevieux.araknemu.data.world.repository.environment.npc.MarketplaceBotPriceRepository;
import fr.quatrevieux.araknemu.data.world.repository.job.CraftRecipeRepository;
import fr.quatrevieux.araknemu.data.world.repository.job.JobSkillRepository;
import fr.quatrevieux.araknemu.data.world.repository.monster.MonsterRewardItemRepository;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.activity.ActivityService;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.item.ItemService;
import org.apache.logging.log4j.LogManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MarketplaceBotTest extends GameBaseCase {
    private MarketplaceService service;
    private ItemService itemService;
    private GameMarketplace resources;
    private GameMarketplace equipments;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet
            .pushItemTemplates()
            .pushItemSets()
            .pushMarketplaceBotPrice(284, 10)
            .pushMarketplaceBotPrice(39, 100)
            .pushMarketplaceBotPrice(2425, 1000)
            .pushMarketplaceBotPrice(40404, 50) // Unknown item : ignored
            .use(Account.class)
            .use(AccountBank.class)
            .use(MonsterRewardItem.class)
            .use(JobSkill.class)
            .use(CraftRecipe.class)
        ;

        dataSet.pushMarketplace(new Marketplace(546, new int[] {48}, 2, 10, 20, 72));
        dataSet.pushMarketplace(new Marketplace(574, new int[] {1}, 2, 200, 20, 72));

        setConfigValue("marketplace.bot.enabled", "true");

        service = container.get(MarketplaceService.class);
        itemService = container.get(ItemService.class);
        resources = service.get(546);
        equipments = service.get(574);
    }

    private MarketplaceBot bot() {
        return new MarketplaceBot(
            service,
            container.get(MarketplaceBotPriceRepository.class),
            itemService,
            configuration.marketplaceBot(),
            container.get(ActivityService.class),
            container.get(MonsterRewardItemRepository.class),
            container.get(JobSkillRepository.class),
            container.get(CraftRecipeRepository.class)
        );
    }

    @Test
    void refillRareResourceShouldBeExpensiveAndSoldByUnit() throws Exception {
        setConfigValue("marketplace.bot.linesPerType", "1");
        setConfigValue("marketplace.bot.lotsPerLine", "3");
        setConfigValue("marketplace.bot.equipments", "false");

        // Dropped at 0.001% : rarity of (1 / 0.001) ^ 0.75 = 177.8
        dataSet.pushRewardItem(new MonsterRewardItem(36, 284, 1, 100, 0.001));

        assertEquals(1, bot().refill(Instant.now()));

        MarketplaceListing listing = resources.listings(MarketplaceBot.ACCOUNT_ID).get(0);
        double expected = 10 * Math.pow(1000, 0.75);

        assertEquals(284, listing.templateId());
        assertEquals(1, listing.quantity());
        assertTrue(listing.price() >= Math.round(expected * 0.84), "price " + listing.price());
        assertTrue(listing.price() <= Math.round(expected * 1.16), "price " + listing.price());
    }

    @Test
    void refillHarvestedResourceShouldIgnoreTheDropRate() throws Exception {
        setConfigValue("marketplace.bot.linesPerType", "1");
        setConfigValue("marketplace.bot.lotsPerLine", "3");
        setConfigValue("marketplace.bot.equipments", "false");

        dataSet.pushRewardItem(new MonsterRewardItem(36, 284, 1, 100, 0.001));
        dataSet.pushJobSkill(new JobSkill(1000, 36, 284, 1));

        assertEquals(3, bot().refill(Instant.now()));

        for (MarketplaceListing listing : resources.listings(MarketplaceBot.ACCOUNT_ID)) {
            assertTrue(listing.price() <= Math.round(listing.quantity() * 10 * 1.15) + 1, "price " + listing.price());
        }
    }

    @Test
    void refillRarityDisabled() throws Exception {
        setConfigValue("marketplace.bot.linesPerType", "1");
        setConfigValue("marketplace.bot.lotsPerLine", "3");
        setConfigValue("marketplace.bot.equipments", "false");
        setConfigValue("marketplace.bot.rarityExponent", "0");

        dataSet.pushRewardItem(new MonsterRewardItem(36, 284, 1, 100, 0.001));

        assertEquals(3, bot().refill(Instant.now()));

        for (MarketplaceListing listing : resources.listings(MarketplaceBot.ACCOUNT_ID)) {
            assertTrue(listing.price() <= Math.round(listing.quantity() * 10 * 1.15) + 1, "price " + listing.price());
        }
    }

    @Test
    void preloadDisabled() {
        setConfigValue("marketplace.bot.enabled", "false");

        MarketplaceBot bot = bot();
        bot.preload(LogManager.getLogger());

        assertEquals("marketplace.bot", bot.name());
        assertTrue(resources.all().isEmpty());
    }

    @Test
    void refillResources() {
        setConfigValue("marketplace.bot.linesPerType", "1");
        setConfigValue("marketplace.bot.lotsPerLine", "2");
        setConfigValue("marketplace.bot.equipments", "false");

        assertEquals(2, bot().refill(Instant.now()));

        List<MarketplaceListing> listings = resources.listings(MarketplaceBot.ACCOUNT_ID);
        Set<Integer> quantities = listings.stream().map(MarketplaceListing::quantity).collect(Collectors.toSet());

        assertEquals(2, listings.size());
        assertEquals(2, quantities.size());

        for (MarketplaceListing listing : listings) {
            assertEquals(284, listing.templateId());
            assertTrue(listing.price() >= Math.round(listing.quantity() * 10 * 0.85 * 0.9), "price " + listing.price());
            assertTrue(listing.price() <= Math.round(listing.quantity() * 10 * 1.15) + 1, "price " + listing.price());
        }

        assertTrue(equipments.all().isEmpty());
        assertEquals(0, bot().refill(Instant.now()), "The offer is already complete");
    }

    @Test
    void refillEquipments() {
        setConfigValue("marketplace.bot.linesPerType", "2");
        setConfigValue("marketplace.bot.lotsPerLine", "3");

        bot().refill(Instant.now());

        List<MarketplaceListing> listings = equipments.listings(MarketplaceBot.ACCOUNT_ID);
        Set<Integer> templates = new HashSet<>();

        assertEquals(6, listings.size());

        for (MarketplaceListing listing : listings) {
            assertEquals(1, listing.quantity());
            templates.add(listing.templateId());
        }

        assertEquals(new HashSet<>(List.of(39, 2425)), templates);
    }

    @Test
    void refillShouldRespectMaxLevelAndExclusions() {
        setConfigValue("marketplace.bot.maxLevel", "2");
        bot().refill(Instant.now());
        assertTrue(equipments.all().stream().allMatch(listing -> listing.templateId() == 39));
        assertFalse(resources.all().isEmpty());

        equipments.all().forEach(equipments::remove);
        resources.all().forEach(resources::remove);

        setConfigValue("marketplace.bot.maxLevel", "200");
        setConfigValue("marketplace.bot.excludedItems", "39");
        setConfigValue("marketplace.bot.excludedTypes", "48");
        bot().refill(Instant.now());
        assertTrue(resources.all().isEmpty());
        assertTrue(equipments.all().stream().allMatch(listing -> listing.templateId() == 2425));
    }

    @Test
    void neverCheaperThanPlayers() {
        setConfigValue("marketplace.bot.linesPerType", "1");
        setConfigValue("marketplace.bot.lotsPerLine", "3");
        setConfigValue("marketplace.bot.equipments", "false");

        resources.add(2, itemService.create(284), 10, 5000, Instant.now());

        bot().refill(Instant.now());

        for (MarketplaceListing listing : resources.listings(MarketplaceBot.ACCOUNT_ID)) {
            if (listing.quantity() == 10) {
                assertEquals(5000, listing.price());
            } else {
                assertTrue(listing.price() < 5000);
            }
        }

        assertEquals(4, resources.all().size(), "The listing of the player stays");
    }

    @Test
    void saleAndExpirationOfTheBotItems() throws Exception {
        setConfigValue("marketplace.bot.linesPerType", "1");
        setConfigValue("marketplace.bot.lotsPerLine", "1");
        setConfigValue("marketplace.bot.equipments", "false");

        MarketplaceItemRepository repository = container.get(MarketplaceItemRepository.class);
        ExplorationPlayer player = explorationPlayer();
        player.inventory().addKamas(100000);

        bot().refill(Instant.now());
        MarketplaceListing sold = resources.listings(MarketplaceBot.ACCOUNT_ID).get(0);
        int index = sold.quantity() == 1 ? 1 : (sold.quantity() == 10 ? 2 : 3);

        service.buy(resources, player, sold.lineId(), index, sold.price());

        assertFalse(repository.has(sold.entity()), "The kamas of the bot are destroyed");

        MarketplaceListing expired = resources.add(MarketplaceBot.ACCOUNT_ID, itemService.create(284), 1, 15, Instant.now().minus(Duration.ofHours(73)));
        service.expire(Instant.now());

        assertFalse(repository.has(expired.entity()), "The unsold items of the bot are destroyed");
        assertTrue(resources.all().isEmpty());
    }
}
