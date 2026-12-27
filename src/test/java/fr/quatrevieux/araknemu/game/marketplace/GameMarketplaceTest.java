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
import fr.quatrevieux.araknemu.data.living.repository.marketplace.MarketplaceItemRepository;
import fr.quatrevieux.araknemu.data.world.entity.environment.npc.Marketplace;
import fr.quatrevieux.araknemu.data.world.transformer.ItemEffectsTransformer;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.area.ExplorationSubArea;
import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.item.ItemService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameMarketplaceTest extends GameBaseCase {
    private GameMarketplace marketplace;
    private ItemService itemService;
    private MarketplaceItemRepository repository;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushItemTemplates().pushItemSets();
        itemService = container.get(ItemService.class);
        repository = container.get(MarketplaceItemRepository.class);
        marketplace = new GameMarketplace(new Marketplace(546, new int[] {48, 1, 10}, 2, 10, 2, 72), 1, repository, new ItemEffectsTransformer());
    }

    @Test
    void lotSize() {
        assertEquals(1, GameMarketplace.lotSize(1));
        assertEquals(10, GameMarketplace.lotSize(2));
        assertEquals(100, GameMarketplace.lotSize(3));
        assertEquals(0, GameMarketplace.lotSize(0));
        assertEquals(0, GameMarketplace.lotSize(4));
        assertEquals("1,10,100", GameMarketplace.lotSizes());
    }

    @Test
    void accepts() {
        assertTrue(marketplace.accepts(itemService.create(284)));
        assertTrue(marketplace.accepts(itemService.create(39)));
        assertFalse(marketplace.accepts(itemService.create(2641))); // Bad type
        assertFalse(marketplace.accepts(itemService.create(2428))); // Level 20
    }

    @Test
    void tax() {
        assertEquals(10, marketplace.tax(500));
        assertEquals(1, marketplace.tax(10));
        assertEquals(0, new GameMarketplace(new Marketplace(1, new int[0], 0, 10, 2, 72), 1, repository, new ItemEffectsTransformer()).tax(500));
    }

    @Test
    void taxWithRate() {
        assertEquals(5, marketplace.tax(500, 1));
        assertEquals(1, marketplace.tax(10, 1));
        assertEquals(0, marketplace.tax(500, 0));
    }

    @Test
    void taxRateInTheCityOfTheAlignment() {
        ExplorationSubArea bonta = subArea(Alignment.BONTARIAN, false);
        ExplorationSubArea brakmar = subArea(Alignment.BRAKMARIAN, false);
        ExplorationSubArea village = subArea(Alignment.BONTARIAN, true);
        ExplorationSubArea astrub = subArea(Alignment.NEUTRAL, false);

        assertEquals(1, marketplace.taxRate(bonta, Alignment.BONTARIAN));
        assertEquals(1, marketplace.taxRate(brakmar, Alignment.BRAKMARIAN));

        assertEquals(2, marketplace.taxRate(bonta, Alignment.BRAKMARIAN));
        assertEquals(2, marketplace.taxRate(bonta, Alignment.NONE));
        assertEquals(2, marketplace.taxRate(village, Alignment.BONTARIAN));
        assertEquals(2, marketplace.taxRate(astrub, Alignment.NEUTRAL));

        // The tax of the marketplace is already lower
        GameMarketplace lowTax = new GameMarketplace(new Marketplace(1, new int[0], 0.5, 10, 2, 72), 1, repository, new ItemEffectsTransformer());
        assertEquals(0.5, lowTax.taxRate(bonta, Alignment.BONTARIAN));
    }

    @Test
    void taxRateOfTheSeller() throws Exception {
        ExplorationPlayer player = explorationPlayer();

        assertEquals(2, marketplace.taxRate(player));

        player.player().properties().alignment().change(Alignment.BONTARIAN);
        ExplorationSubArea subArea = player.map().subArea();

        assertEquals(!subArea.conquestable() && subArea.alignment() == Alignment.BONTARIAN ? 1 : 2, marketplace.taxRate(player));
    }

    private ExplorationSubArea subArea(Alignment alignment, boolean conquestable) {
        ExplorationSubArea subArea = Mockito.mock(ExplorationSubArea.class);

        Mockito.when(subArea.alignment()).thenReturn(alignment);
        Mockito.when(subArea.conquestable()).thenReturn(conquestable);

        return subArea;
    }

    @Test
    void addAndListings() {
        Instant now = Instant.now();
        MarketplaceListing listing = marketplace.add(3, itemService.create(284), 10, 500, now);
        marketplace.add(4, itemService.create(284), 1, 60, now);

        assertTrue(listing.id() > 0);
        assertEquals(3, listing.accountId());
        assertEquals(284, listing.templateId());
        assertEquals(10, listing.quantity());
        assertEquals(500, listing.price());
        assertTrue(repository.has(listing.entity()));

        assertEquals(Arrays.asList(listing), marketplace.listings(3));
        assertSame(listing, marketplace.listing(3, listing.id()));
        assertNull(marketplace.listing(4, listing.id()));
        assertEquals(2, marketplace.all().size());
    }

    @Test
    void canSell() {
        marketplace.add(3, itemService.create(284), 10, 500, Instant.now());
        assertTrue(marketplace.canSell(3));

        marketplace.add(3, itemService.create(284), 10, 500, Instant.now());
        assertFalse(marketplace.canSell(3));
        assertTrue(marketplace.canSell(4));
    }

    @Test
    void linesAndCheapest() {
        Item salt = itemService.create(284);
        Item amulet = itemService.create(39);
        MarketplaceListing listing1 = marketplace.add(3, salt, 10, 500, Instant.now());
        MarketplaceListing listing2 = marketplace.add(4, salt, 10, 400, Instant.now());
        MarketplaceListing listing3 = marketplace.add(4, salt, 1, 60, Instant.now());
        MarketplaceListing listing4 = marketplace.add(4, amulet, 1, 1000, Instant.now());

        assertEquals(listing1.lineId(), listing2.lineId());
        assertEquals(listing1.lineId(), listing3.lineId());
        assertNotEquals(listing1.lineId(), listing4.lineId());

        List<GameMarketplace.Line> lines = marketplace.lines(284);
        assertEquals(1, lines.size());
        assertEquals(listing1.lineId(), lines.get(0).id());
        assertEquals(284, lines.get(0).templateId());
        assertArrayEquals(new long[] {60, 400, 0}, lines.get(0).prices());

        assertSame(listing2, marketplace.cheapest(listing1.lineId(), 10));
        assertSame(listing3, marketplace.cheapest(listing1.lineId(), 1));
        assertNull(marketplace.cheapest(listing1.lineId(), 100));

        assertArrayEquals(new long[] {1000, 0, 0}, marketplace.line(listing4.lineId()).prices());
        assertNull(marketplace.line(404));
    }

    @Test
    void templatesAndHas() {
        marketplace.add(3, itemService.create(284), 10, 500, Instant.now());
        marketplace.add(3, itemService.create(39), 1, 500, Instant.now());

        assertEquals(Arrays.asList(284), Arrays.asList(marketplace.templates(48).toArray()));
        assertEquals(Arrays.asList(39), Arrays.asList(marketplace.templates(1).toArray()));
        assertTrue(marketplace.templates(10).isEmpty());
        assertTrue(marketplace.has(284));
        assertFalse(marketplace.has(2422));
    }

    @Test
    void remove() {
        MarketplaceListing listing = marketplace.add(3, itemService.create(284), 10, 500, Instant.now());

        assertTrue(marketplace.remove(listing));
        assertFalse(marketplace.remove(listing));
        assertFalse(marketplace.has(284));
        assertNull(marketplace.line(listing.lineId()));
    }

    @Test
    void expiredAndRemainingHours() {
        Instant now = Instant.now();
        MarketplaceListing old = marketplace.add(3, itemService.create(284), 10, 500, now.minus(Duration.ofHours(73)));
        MarketplaceListing recent = marketplace.add(3, itemService.create(284), 1, 50, now.minus(Duration.ofMinutes(90)));

        assertEquals(Arrays.asList(old), marketplace.expired(now));
        assertTrue(old.expired(now, 72));
        assertFalse(recent.expired(now, 72));
        assertEquals(0, old.remainingHours(now, 72));
        assertEquals(71, recent.remainingHours(now, 72));
    }
}
