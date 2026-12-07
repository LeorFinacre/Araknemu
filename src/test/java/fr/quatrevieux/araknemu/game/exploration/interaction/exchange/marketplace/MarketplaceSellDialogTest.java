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

package fr.quatrevieux.araknemu.game.exploration.interaction.exchange.marketplace;

import fr.quatrevieux.araknemu.data.living.entity.account.Account;
import fr.quatrevieux.araknemu.data.living.entity.account.AccountBank;
import fr.quatrevieux.araknemu.data.world.entity.environment.npc.Marketplace;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.exchange.ExchangeType;
import fr.quatrevieux.araknemu.game.exploration.npc.GameNpc;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.marketplace.GameMarketplace;
import fr.quatrevieux.araknemu.game.marketplace.MarketplaceListing;
import fr.quatrevieux.araknemu.game.marketplace.MarketplaceService;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeCreated;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeLeaved;
import fr.quatrevieux.araknemu.network.game.out.exchange.marketplace.MarketplaceAveragePrice;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.network.game.out.exchange.marketplace.MarketplaceSellList;
import fr.quatrevieux.araknemu.network.game.out.exchange.marketplace.MarketplaceSellMovement;
import fr.quatrevieux.araknemu.network.game.out.info.MarketplaceMessage;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MarketplaceSellDialogTest extends GameBaseCase {
    private ExplorationPlayer player;
    private ItemService itemService;
    private MarketplaceService service;
    private GameMarketplace marketplace;
    private GameNpc npc;
    private MarketplaceSellDialog dialog;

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
        dataSet.pushMarketplace(new Marketplace(546, new int[] {48, 1}, 2, 10, 2, 72));

        player = explorationPlayer();
        itemService = container.get(ItemService.class);
        service = container.get(MarketplaceService.class);
        marketplace = service.get(546);

        npc = Mockito.mock(GameNpc.class);
        Mockito.when(npc.id()).thenReturn(-50);

        dialog = new MarketplaceSellDialog(player, npc, marketplace, service);
        player.interactions().start(dialog);
        requestStack.clear();
    }

    @Test
    void start() {
        MarketplaceListing listing = marketplace.add(player.account().id(), itemService.create(284), 10, 500, Instant.now());
        marketplace.add(2, itemService.create(284), 10, 500, Instant.now());

        player.interactions().remove();
        player.interactions().start(dialog);

        requestStack.assertAll(
            ExchangeCreated.withData(ExchangeType.HDV_SELL, "1,10,100;48,1;2;10;2;-50;72"),
            "EL" + listing.id() + ";10;284;;500;72"
        );
        assertSame(marketplace, dialog.marketplace());
    }

    @Test
    void leave() {
        dialog.leave();

        assertFalse(player.interactions().interacting());
        requestStack.assertLast(ExchangeLeaved.accepted());
    }

    @Test
    void stop() {
        player.interactions().stop();

        assertFalse(player.interactions().interacting());
        requestStack.assertLast(ExchangeLeaved.accepted());
    }

    @Test
    void averagePrice() {
        marketplace.add(2, itemService.create(284), 10, 500, Instant.now());

        dialog.averagePrice(284);

        requestStack.assertLast(new MarketplaceAveragePrice(284, 50));
    }

    @Test
    void sell() {
        InventoryEntry entry = player.inventory().add(itemService.create(284), 20);
        requestStack.clear();

        dialog.item(entry.id(), 2, 500);

        MarketplaceListing listing = marketplace.listings(player.account().id()).get(0);

        assertEquals(10, entry.quantity());
        requestStack.assertLast(MarketplaceSellMovement.added(listing, Instant.now(), 72));
        requestStack.assertLast("EmK+" + listing.id() + "|10|284||500|72");
    }

    @Test
    void sellError() {
        InventoryEntry entry = player.inventory().add(itemService.create(2641), 1);
        requestStack.clear();

        dialog.item(entry.id(), 1, 500);

        requestStack.assertLast(MarketplaceMessage.badItem());
        assertTrue(marketplace.all().isEmpty());
    }

    @Test
    void sellInvalidIgnored() {
        dialog.item(404, 1, 500);

        requestStack.assertEmpty();
    }

    @Test
    void takeBack() {
        InventoryEntry entry = player.inventory().add(itemService.create(284), 20);
        dialog.item(entry.id(), 2, 500);
        MarketplaceListing listing = marketplace.listings(player.account().id()).get(0);
        requestStack.clear();

        dialog.item(listing.id(), -10, 0);

        assertEquals(20, entry.quantity());
        requestStack.assertLast("EmK-" + listing.id());
        assertTrue(marketplace.all().isEmpty());
    }
}
