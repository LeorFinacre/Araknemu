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

package fr.quatrevieux.araknemu.game.handler.exchange.marketplace;

import fr.quatrevieux.araknemu.data.living.entity.account.Account;
import fr.quatrevieux.araknemu.data.living.entity.account.AccountBank;
import fr.quatrevieux.araknemu.data.world.entity.environment.npc.Marketplace;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.marketplace.MarketplaceBuyDialog;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.marketplace.MarketplaceSellDialog;
import fr.quatrevieux.araknemu.game.exploration.npc.GameNpc;
import fr.quatrevieux.araknemu.game.handler.exchange.movement.SetExchangeItems;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.marketplace.GameMarketplace;
import fr.quatrevieux.araknemu.game.marketplace.MarketplaceListing;
import fr.quatrevieux.araknemu.game.marketplace.MarketplaceService;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.network.game.in.exchange.marketplace.MarketplaceAveragePriceRequest;
import fr.quatrevieux.araknemu.network.game.in.exchange.marketplace.MarketplaceBuyRequest;
import fr.quatrevieux.araknemu.network.game.in.exchange.marketplace.MarketplaceLinesRequest;
import fr.quatrevieux.araknemu.network.game.in.exchange.marketplace.MarketplaceSearchRequest;
import fr.quatrevieux.araknemu.network.game.in.exchange.marketplace.MarketplaceTemplatesRequest;
import fr.quatrevieux.araknemu.network.game.in.exchange.movement.ItemsMovement;
import fr.quatrevieux.araknemu.network.game.out.info.MarketplaceMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MarketplaceHandlersTest extends GameBaseCase {
    private ExplorationPlayer player;
    private ItemService itemService;
    private MarketplaceService service;
    private GameMarketplace marketplace;
    private GameNpc npc;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet
            .pushItemTemplates()
            .pushItemSets()
            .use(Account.class)
            .use(AccountBank.class)
        ;

        dataSet.push(new Account(-1, "toto", "", "bob"));
        dataSet.push(new Account(-1, "seller", "", "Seller"));
        dataSet.pushMarketplace(new Marketplace(546, new int[] {48}, 2, 10, 2, 72));

        player = explorationPlayer();
        itemService = container.get(ItemService.class);
        service = container.get(MarketplaceService.class);
        marketplace = service.get(546);

        npc = Mockito.mock(GameNpc.class);
        Mockito.when(npc.id()).thenReturn(-50);
    }

    @Test
    void buyWindow() throws Exception {
        MarketplaceListing listing = marketplace.add(2, itemService.create(284), 10, 500, Instant.now());
        player.interactions().start(new MarketplaceBuyDialog(player, npc, marketplace, service));
        requestStack.clear();

        new ListMarketplaceTemplates().handle(session, new MarketplaceTemplatesRequest(48));
        requestStack.assertLast("EHL48|284");

        new ListMarketplaceLines().handle(session, new MarketplaceLinesRequest(284));
        requestStack.assertLast("EHl284|" + listing.lineId() + ";;;500;");

        new SendMarketplaceAveragePrice().handle(session, new MarketplaceAveragePriceRequest(284));
        requestStack.assertLast("EHP284|50");

        new SearchMarketplaceItem().handle(session, new MarketplaceSearchRequest(48, 39));
        requestStack.assertLast("EHSE");

        new BuyMarketplaceItem().handle(session, new MarketplaceBuyRequest(listing.lineId(), 2, 500));
        requestStack.assertOne(MarketplaceMessage.lotBought());
        assertTrue(marketplace.all().isEmpty());

        assertEquals(MarketplaceTemplatesRequest.class, new ListMarketplaceTemplates().packet());
        assertEquals(MarketplaceLinesRequest.class, new ListMarketplaceLines().packet());
        assertEquals(MarketplaceAveragePriceRequest.class, new SendMarketplaceAveragePrice().packet());
        assertEquals(MarketplaceSearchRequest.class, new SearchMarketplaceItem().packet());
        assertEquals(MarketplaceBuyRequest.class, new BuyMarketplaceItem().packet());
    }

    @Test
    void sellWindow() throws Exception {
        InventoryEntry entry = player.inventory().add(itemService.create(284), 20);
        player.interactions().start(new MarketplaceSellDialog(player, npc, marketplace, service));
        requestStack.clear();

        new SetExchangeItems().handle(session, new ItemsMovement(entry.id(), 2, 500));

        assertEquals(10, entry.quantity());
        assertEquals(1, marketplace.all().size());

        new SendMarketplaceAveragePrice().handle(session, new MarketplaceAveragePriceRequest(284));
        requestStack.assertLast("EHP284|50");

        assertThrows(IllegalArgumentException.class, () -> new ListMarketplaceTemplates().handle(session, new MarketplaceTemplatesRequest(48)));
    }
}
