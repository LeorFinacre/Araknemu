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

import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.data.world.entity.environment.npc.Marketplace;
import fr.quatrevieux.araknemu.data.world.transformer.ItemEffectsTransformer;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.data.living.repository.marketplace.MarketplaceItemRepository;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.marketplace.GameMarketplace;
import fr.quatrevieux.araknemu.game.marketplace.MarketplaceListing;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MarketplacePacketsTest extends GameBaseCase {
    private GameMarketplace marketplace;
    private ItemService itemService;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushItemTemplates().pushItemSets();
        itemService = container.get(ItemService.class);
        marketplace = new GameMarketplace(new Marketplace(546, new int[] {1, 48}, 2, 10, 2, 72), 1, container.get(MarketplaceItemRepository.class), new ItemEffectsTransformer());
    }

    @Test
    void sellListAndMovement() {
        Instant now = Instant.now();
        MarketplaceListing salt = marketplace.add(1, itemService.create(284), 10, 500, now.minus(Duration.ofHours(2)));
        MarketplaceListing amulet = marketplace.add(1, itemService.create(39), 1, 1000, now);

        assertEquals("EL", new MarketplaceSellList(Collections.emptyList(), now, 72).toString());
        assertEquals(
            "EL" + salt.id() + ";10;284;;500;70|" + amulet.id() + ";1;39;7e#2#0#0#0d0+2;1000;72",
            new MarketplaceSellList(Arrays.asList(salt, amulet), now, 72).toString()
        );
        assertEquals("EmK+" + amulet.id() + "|1|39|7e#2#0#0#0d0+2|1000|72", MarketplaceSellMovement.added(amulet, now, 72).toString());
        assertEquals("EmK-" + amulet.id(), MarketplaceSellMovement.removed(amulet).toString());
    }

    @Test
    void templates() {
        assertEquals("EHL48|284;39", new MarketplaceTemplates(48, Arrays.asList(284, 39)).toString());
        assertEquals("EHL48|", new MarketplaceTemplates(48, Collections.emptyList()).toString());
        assertEquals("EHM-284", MarketplaceTemplateMovement.removed(284).toString());
    }

    @Test
    void lines() {
        MarketplaceListing listing = marketplace.add(1, itemService.create(39), 1, 1000, Instant.now());
        marketplace.add(1, itemService.create(39), 10, 9000, Instant.now());
        GameMarketplace.Line line = marketplace.line(listing.lineId());

        assertEquals("EHl39|" + line.id() + ";7e#2#0#0#0d0+2;1000;9000;", new MarketplaceLines(39, Arrays.asList(line)).toString());
        assertEquals("EHl39", new MarketplaceLines(39, Collections.emptyList()).toString());
        assertEquals("EHm+" + line.id() + "|39|7e#2#0#0#0d0+2|1000|9000|", MarketplaceLineMovement.updated(line).toString());
        assertEquals("EHm-12", MarketplaceLineMovement.removed(12).toString());
    }

    @Test
    void others() {
        assertEquals("EHP284|150", new MarketplaceAveragePrice(284, 150).toString());
        assertEquals("EHSK", MarketplaceSearchResult.found().toString());
        assertEquals("EHSE", MarketplaceSearchResult.notFound().toString());
    }
}
