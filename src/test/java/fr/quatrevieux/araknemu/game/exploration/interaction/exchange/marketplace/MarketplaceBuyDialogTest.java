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
import fr.quatrevieux.araknemu.network.game.out.info.MarketplaceMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MarketplaceBuyDialogTest extends GameBaseCase {
    private ExplorationPlayer player;
    private ItemService itemService;
    private MarketplaceService service;
    private GameMarketplace marketplace;
    private GameNpc npc;
    private MarketplaceBuyDialog dialog;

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

        dialog = new MarketplaceBuyDialog(player, npc, marketplace, service);
        player.interactions().start(dialog);
        requestStack.clear();
    }

    @Test
    void start() {
        player.interactions().remove();
        player.interactions().start(dialog);

        requestStack.assertAll(ExchangeCreated.withData(ExchangeType.HDV_BUY, "1,10,100;48,1;2;10;2;-50;72"));
        assertSame(marketplace, dialog.marketplace());
    }

    @Test
    void leave() {
        dialog.leave();

        assertFalse(player.interactions().interacting());
        requestStack.assertLast(ExchangeLeaved.accepted());
    }

    @Test
    void typeAndTemplate() {
        MarketplaceListing listing = marketplace.add(2, itemService.create(284), 10, 500, Instant.now());
        marketplace.add(2, itemService.create(284), 1, 60, Instant.now());

        dialog.type(48);
        requestStack.assertLast("EHL48|284");

        dialog.type(1);
        requestStack.assertLast("EHL1|");

        dialog.template(284);
        requestStack.assertLast("EHl284|" + listing.lineId() + ";;60;500;");

        dialog.template(39);
        requestStack.assertLast("EHl39");
    }

    @Test
    void search() {
        MarketplaceListing listing = marketplace.add(2, itemService.create(284), 10, 500, Instant.now());

        dialog.search(48, 39);
        requestStack.assertLast("EHSE");

        requestStack.clear();
        dialog.search(48, 284);
        requestStack.assertAll(
            "EHSK",
            "EHL48|284",
            new MarketplaceAveragePrice(284, 50),
            "EHl284|" + listing.lineId() + ";;;500;"
        );
    }

    @Test
    void buyLastLot() {
        MarketplaceListing listing = marketplace.add(2, itemService.create(284), 10, 500, Instant.now());
        requestStack.clear();

        dialog.buy(listing.lineId(), 2, 500);

        requestStack.assertOne(MarketplaceMessage.lotBought());
        requestStack.assertOne("EHm-" + listing.lineId());
        requestStack.assertLast("EHM-284");
        assertTrue(marketplace.all().isEmpty());
    }

    @Test
    void buyWithRemainingLots() {
        MarketplaceListing listing = marketplace.add(2, itemService.create(284), 10, 500, Instant.now());
        marketplace.add(2, itemService.create(284), 10, 700, Instant.now());
        requestStack.clear();

        dialog.buy(listing.lineId(), 2, 500);

        requestStack.assertOne(MarketplaceMessage.lotBought());
        requestStack.assertLast("EHm+" + listing.lineId() + "|284|||700|");
        assertEquals(1, marketplace.all().size());
    }

    @Test
    void buyUnavailable() {
        MarketplaceListing listing = marketplace.add(2, itemService.create(284), 10, 500, Instant.now());
        requestStack.clear();

        dialog.buy(listing.lineId(), 2, 400);

        requestStack.assertLast(MarketplaceMessage.itemUnavailable());
        assertEquals(1, marketplace.all().size());
    }
}
