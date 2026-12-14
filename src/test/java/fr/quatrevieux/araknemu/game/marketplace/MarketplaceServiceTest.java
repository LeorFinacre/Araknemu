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

import java.util.concurrent.atomic.AtomicReference;
import fr.quatrevieux.araknemu.game.marketplace.event.MarketplaceItemTakenBack;
import fr.quatrevieux.araknemu.game.marketplace.event.MarketplaceItemBought;
import fr.quatrevieux.araknemu.game.marketplace.event.MarketplaceItemAdded;
import fr.quatrevieux.araknemu.core.event.SimpleListener;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.data.living.entity.account.Account;
import fr.quatrevieux.araknemu.data.living.entity.account.AccountBank;
import fr.quatrevieux.araknemu.data.living.entity.account.BankItem;
import fr.quatrevieux.araknemu.data.living.entity.marketplace.MarketplaceItem;
import fr.quatrevieux.araknemu.data.living.repository.account.AccountBankRepository;
import fr.quatrevieux.araknemu.data.living.repository.account.BankItemRepository;
import fr.quatrevieux.araknemu.data.living.repository.marketplace.MarketplaceItemRepository;
import fr.quatrevieux.araknemu.data.world.entity.environment.npc.Marketplace;
import fr.quatrevieux.araknemu.data.world.entity.environment.npc.NpcTemplate;
import fr.quatrevieux.araknemu.data.world.repository.environment.npc.MarketplaceRepository;
import fr.quatrevieux.araknemu.data.world.transformer.ItemEffectsTransformer;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.account.AccountService;
import fr.quatrevieux.araknemu.game.account.bank.BankService;
import fr.quatrevieux.araknemu.game.activity.ActivityService;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.exchange.ExchangeType;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.player.PlayerService;
import fr.quatrevieux.araknemu.game.player.event.PlayerLoaded;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.network.game.out.info.MarketplaceMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MarketplaceServiceTest extends GameBaseCase {
    private MarketplaceService service;
    private GameMarketplace marketplace;
    private ExplorationPlayer player;
    private ItemService itemService;
    private MarketplaceItemRepository repository;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet
            .pushItemTemplates()
            .pushItemSets()
            .use(Account.class)
            .use(AccountBank.class)
            .use(BankItem.class)
        ;

        dataSet.push(new Account(-1, "toto", "", "bob"));
        dataSet.push(new Account(-1, "seller", "", "Seller"));
        dataSet.pushMarketplace(new Marketplace(546, new int[] {48, 1, 10}, 2, 10, 2, 72));

        player = explorationPlayer();
        itemService = container.get(ItemService.class);
        repository = container.get(MarketplaceItemRepository.class);
        service = container.get(MarketplaceService.class);
        marketplace = service.get(546);
        requestStack.clear();
    }

    @Test
    void get() {
        assertNotNull(marketplace);
        assertEquals(546, marketplace.id());
        assertNull(service.get(404));
        assertEquals("marketplace", service.name());
    }

    @Test
    void provider() {
        NpcTemplate template = Mockito.mock(NpcTemplate.class);
        Mockito.when(template.id()).thenReturn(546);

        assertEquals(ExchangeType.HDV_SELL, service.provider(ExchangeType.HDV_SELL).load(template).get().type());
        assertEquals(ExchangeType.HDV_BUY, service.provider(ExchangeType.HDV_BUY).load(template).get().type());

        Mockito.when(template.id()).thenReturn(404);
        assertFalse(service.provider(ExchangeType.HDV_SELL).load(template).isPresent());
    }

    @Test
    void sell() {
        InventoryEntry entry = player.inventory().add(itemService.create(284), 20);
        long kamas = player.inventory().kamas();

        MarketplaceListing listing = service.sell(marketplace, player, entry.id(), 2, 500);

        assertEquals(10, entry.quantity());
        assertEquals(kamas - 10, player.inventory().kamas());
        assertEquals(10, listing.quantity());
        assertEquals(500, listing.price());
        assertEquals(player.account().id(), listing.accountId());
        assertTrue(repository.has(listing.entity()));
        assertEquals(1, marketplace.listings(player.account().id()).size());
    }

    @Test
    void sellInvalid() {
        InventoryEntry entry = player.inventory().add(itemService.create(284), 20);

        assertReason(MarketplaceException.Reason.INVALID, () -> service.sell(marketplace, player, entry.id(), 4, 500));
        assertReason(MarketplaceException.Reason.INVALID, () -> service.sell(marketplace, player, entry.id(), 3, 500));
        assertReason(MarketplaceException.Reason.INVALID, () -> service.sell(marketplace, player, entry.id(), 1, 0));
        assertReason(MarketplaceException.Reason.INVALID, () -> service.sell(marketplace, player, 404, 1, 500));
        assertEquals(20, entry.quantity());
    }

    @Test
    void sellBadItem() {
        InventoryEntry badType = player.inventory().add(itemService.create(2641), 1);
        InventoryEntry badLevel = player.inventory().add(itemService.create(2428), 1);

        assertReason(MarketplaceException.Reason.BAD_ITEM, () -> service.sell(marketplace, player, badType.id(), 1, 500));
        assertReason(MarketplaceException.Reason.BAD_ITEM, () -> service.sell(marketplace, player, badLevel.id(), 1, 500));
    }

    @Test
    void sellTooManyItems() {
        InventoryEntry entry = player.inventory().add(itemService.create(284), 30);

        service.sell(marketplace, player, entry.id(), 2, 500);
        service.sell(marketplace, player, entry.id(), 2, 500);

        assertReason(MarketplaceException.Reason.TOO_MANY_ITEMS, () -> service.sell(marketplace, player, entry.id(), 2, 500));
        assertEquals(10, entry.quantity());
    }

    @Test
    void sellCannotPayTax() {
        InventoryEntry entry = player.inventory().add(itemService.create(284), 30);
        player.inventory().removeKamas(player.inventory().kamas() - 5);

        assertReason(MarketplaceException.Reason.CANNOT_PAY_TAX, () -> service.sell(marketplace, player, entry.id(), 2, 1000));
        assertEquals(30, entry.quantity());
        assertEquals(5, player.inventory().kamas());
    }

    @Test
    void takeBack() {
        InventoryEntry entry = player.inventory().add(itemService.create(284), 20);
        MarketplaceListing listing = service.sell(marketplace, player, entry.id(), 2, 500);

        assertReason(MarketplaceException.Reason.INVALID, () -> service.takeBack(marketplace, player, 404));
        assertEquals(listing, service.takeBack(marketplace, player, listing.id()));

        assertEquals(20, entry.quantity());
        assertFalse(repository.has(listing.entity()));
        assertTrue(marketplace.all().isEmpty());
        assertReason(MarketplaceException.Reason.INVALID, () -> service.takeBack(marketplace, player, listing.id()));
    }

    @Test
    void buyFromOfflineSeller() {
        MarketplaceListing listing = marketplace.add(2, itemService.create(284), 10, 500, Instant.now());
        long kamas = player.inventory().kamas();

        assertEquals(listing, service.buy(marketplace, player, listing.lineId(), 2, 500));

        assertEquals(kamas - 500, player.inventory().kamas());
        int quantity = 0;

        for (InventoryEntry entry : player.inventory()) {
            if (entry.templateId() == 284) {
                quantity += entry.quantity();
            }
        }

        assertEquals(10, quantity);
        assertTrue(marketplace.all().isEmpty());
        assertEquals(500, container.get(AccountBankRepository.class).get(new AccountBank(2, configuration.id(), 0)).kamas());
        assertEquals(MarketplaceItem.State.SOLD, repository.get(listing.entity()).state());
        assertEquals(500, service.averagePrice(284) * 10);
    }

    @Test
    void buyFromOnlineSeller() throws Exception {
        MarketplaceListing listing = marketplace.add(player.account().id(), itemService.create(284), 10, 500, Instant.now());
        ExplorationPlayer buyer = makeOtherExplorationPlayer();
        buyer.inventory().addKamas(1000);

        service.buy(marketplace, buyer, listing.lineId(), 2, 500);

        requestStack.assertOne(MarketplaceMessage.itemSold(500, 284, 10));
        assertFalse(repository.has(listing.entity()));
        assertEquals(500, container.get(AccountBankRepository.class).get(new AccountBank(player.account().id(), configuration.id(), 0)).kamas());
    }

    @Test
    void buyErrors() {
        MarketplaceListing listing = marketplace.add(2, itemService.create(284), 10, 500, Instant.now());

        assertReason(MarketplaceException.Reason.INVALID, () -> service.buy(marketplace, player, listing.lineId(), 5, 500));
        assertReason(MarketplaceException.Reason.UNAVAILABLE, () -> service.buy(marketplace, player, listing.lineId(), 2, 400));
        assertReason(MarketplaceException.Reason.UNAVAILABLE, () -> service.buy(marketplace, player, listing.lineId(), 1, 500));
        assertReason(MarketplaceException.Reason.UNAVAILABLE, () -> service.buy(marketplace, player, 404, 2, 500));

        player.inventory().removeKamas(player.inventory().kamas() - 100);
        assertReason(MarketplaceException.Reason.NOT_ENOUGH_KAMAS, () -> service.buy(marketplace, player, listing.lineId(), 2, 500));

        assertEquals(1, marketplace.all().size());
        assertEquals(100, player.inventory().kamas());
    }

    @Test
    void averagePrice() {
        assertEquals(0, service.averagePrice(284));

        marketplace.add(2, itemService.create(284), 10, 500, Instant.now());
        marketplace.add(2, itemService.create(284), 1, 70, Instant.now());

        assertEquals(60, service.averagePrice(284));
    }

    @Test
    void expireOfflineSeller() {
        MarketplaceListing listing = marketplace.add(2, itemService.create(284), 10, 500, Instant.now().minus(Duration.ofHours(73)));
        marketplace.add(2, itemService.create(284), 1, 50, Instant.now());

        service.expire(Instant.now());

        assertEquals(1, marketplace.all().size());
        assertEquals(MarketplaceItem.State.EXPIRED, repository.get(listing.entity()).state());

        List<BankItem> items = new ArrayList<>(container.get(BankItemRepository.class).byBank(new AccountBank(2, configuration.id(), 0)));
        assertEquals(1, items.size());
        assertEquals(284, items.get(0).itemTemplateId());
        assertEquals(10, items.get(0).quantity());
    }

    @Test
    void expireOnlineSeller() {
        MarketplaceListing listing = marketplace.add(player.account().id(), itemService.create(284), 10, 500, Instant.now().minus(Duration.ofHours(73)));

        service.expire(Instant.now());

        requestStack.assertOne(MarketplaceMessage.itemExpired());
        assertFalse(repository.has(listing.entity()));
        assertTrue(marketplace.all().isEmpty());
    }

    @Test
    void notificationsOnLogin() {
        MarketplaceItem sold = repository.add(new MarketplaceItem(-1, 546, player.account().id(), configuration.id(), 284, Collections.emptyList(), 10, 500, Instant.now(), MarketplaceItem.State.SOLD));
        MarketplaceItem expired = repository.add(new MarketplaceItem(-1, 546, player.account().id(), configuration.id(), 39, Collections.emptyList(), 1, 50, Instant.now(), MarketplaceItem.State.EXPIRED));
        MarketplaceItem other = repository.add(new MarketplaceItem(-1, 546, 2, configuration.id(), 39, Collections.emptyList(), 1, 50, Instant.now(), MarketplaceItem.State.SOLD));

        MarketplaceService newService = new MarketplaceService(
            container.get(MarketplaceRepository.class),
            repository,
            new ItemEffectsTransformer(),
            itemService,
            container.get(AccountService.class),
            container.get(BankService.class),
            container.get(PlayerService.class),
            container.get(ActivityService.class),
            configuration.id()
        );

        assertTrue(newService.get(546).all().isEmpty());

        Listener<PlayerLoaded> listener = (Listener<PlayerLoaded>) newService.listeners()[0];
        assertEquals(PlayerLoaded.class, listener.event());

        listener.on(new PlayerLoaded(player.player()));

        requestStack.assertAll(
            MarketplaceMessage.itemSoldOffline(500, 284, 10),
            MarketplaceMessage.itemExpired()
        );
        assertFalse(repository.has(sold));
        assertFalse(repository.has(expired));
        assertTrue(repository.has(other));

        requestStack.clear();
        listener.on(new PlayerLoaded(player.player()));
        requestStack.assertEmpty();
    }

    @Test
    void loadItemsOnSale() {
        repository.add(new MarketplaceItem(546, 2, configuration.id(), 284, Collections.emptyList(), 10, 500, Instant.now()));
        repository.add(new MarketplaceItem(404, 2, configuration.id(), 284, Collections.emptyList(), 10, 500, Instant.now()));

        MarketplaceService newService = new MarketplaceService(
            container.get(MarketplaceRepository.class),
            repository,
            new ItemEffectsTransformer(),
            itemService,
            container.get(AccountService.class),
            container.get(BankService.class),
            container.get(PlayerService.class),
            container.get(ActivityService.class),
            configuration.id()
        );

        assertEquals(1, newService.get(546).all().size());
        assertEquals(284, newService.get(546).all().get(0).item().template().id());
    }

    private void assertReason(MarketplaceException.Reason reason, Runnable action) {
        assertEquals(reason, assertThrows(MarketplaceException.class, action::run).reason());
    }

    @Test
    void sellTakeBackAndBuyShouldDispatchEvents() throws Exception {
        AtomicReference<MarketplaceItemAdded> added = new AtomicReference<>();
        AtomicReference<MarketplaceItemTakenBack> takenBack = new AtomicReference<>();
        AtomicReference<MarketplaceItemBought> bought = new AtomicReference<>();

        player.player().dispatcher().add(new SimpleListener<>(MarketplaceItemAdded.class, added::set));
        // Only one SimpleListener per dispatcher : use the exploration dispatcher (the events are dispatched to all the session scopes)
        player.dispatcher().add(new SimpleListener<>(MarketplaceItemTakenBack.class, takenBack::set));

        InventoryEntry entry = player.inventory().add(itemService.create(284), 20);
        MarketplaceListing listing = service.sell(marketplace, player, entry.id(), 2, 500);

        assertSame(marketplace, added.get().marketplace());
        assertSame(listing, added.get().listing());
        assertEquals(10, added.get().tax());

        service.takeBack(marketplace, player, listing.id());
        assertSame(listing, takenBack.get().listing());

        MarketplaceListing onSale = marketplace.add(2, itemService.create(284), 10, 500, Instant.now());
        ExplorationPlayer buyer = makeOtherExplorationPlayer();
        buyer.inventory().addKamas(1000);
        buyer.player().dispatcher().add(new SimpleListener<>(MarketplaceItemBought.class, bought::set));

        service.buy(marketplace, buyer, onSale.lineId(), 2, 500);

        assertSame(marketplace, bought.get().marketplace());
        assertSame(onSale, bought.get().listing());
    }
}
