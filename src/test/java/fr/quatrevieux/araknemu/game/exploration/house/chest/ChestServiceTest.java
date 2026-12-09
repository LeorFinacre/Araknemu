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

package fr.quatrevieux.araknemu.game.exploration.house.chest;

import fr.quatrevieux.araknemu.core.event.ListenerAggregate;
import fr.quatrevieux.araknemu.data.living.entity.account.Account;
import fr.quatrevieux.araknemu.data.living.entity.account.AccountBank;
import fr.quatrevieux.araknemu.data.living.entity.account.BankItem;
import fr.quatrevieux.araknemu.data.living.entity.account.HouseChestItem;
import fr.quatrevieux.araknemu.data.living.entity.account.HouseChestStorage;
import fr.quatrevieux.araknemu.data.living.entity.account.HouseOwner;
import fr.quatrevieux.araknemu.data.living.repository.account.AccountBankRepository;
import fr.quatrevieux.araknemu.data.living.repository.account.BankItemRepository;
import fr.quatrevieux.araknemu.data.living.repository.account.HouseChestItemRepository;
import fr.quatrevieux.araknemu.data.living.repository.account.HouseChestStorageRepository;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.exchange.ExchangeType;
import fr.quatrevieux.araknemu.game.exploration.house.HouseService;
import fr.quatrevieux.araknemu.game.exploration.house.event.HouseSold;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.ExchangeDialog;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.item.inventory.ItemEntry;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeCreated;
import fr.quatrevieux.araknemu.network.game.out.exchange.movement.storage.StorageMovementError;
import fr.quatrevieux.araknemu.network.game.out.house.ChestLockState;
import fr.quatrevieux.araknemu.network.game.out.info.PropertyError;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChestServiceTest extends GameBaseCase {
    private ChestService service;
    private HouseService houseService;
    private ExplorationPlayer player;
    private ItemService itemService;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet
            .pushHouses()
            .pushHouseChests()
            .pushItemTemplates()
            .pushItemSets()
            .use(HouseOwner.class)
            .use(HouseChestStorage.class)
            .use(HouseChestItem.class)
            .use(Account.class)
            .use(AccountBank.class)
            .use(BankItem.class)
        ;

        player = explorationPlayer();
        itemService = container.get(ItemService.class);
        houseService = container.get(HouseService.class);
        service = container.get(ChestService.class);
        requestStack.clear();
    }

    /**
     * Give the house 66 to the account of the current player, and load the services
     */
    private void ownHouse() {
        dataSet.push(new HouseOwner(66, configuration.id(), player.account().id(), 0, ""));
        init();
    }

    private void init() {
        houseService.init(container.get(Logger.class));
        service.init(container.get(Logger.class));
    }

    @Test
    void name() {
        assertEquals("house_chest", service.name());
    }

    @Test
    void initAndGetters() {
        dataSet.push(new HouseChestStorage(2, configuration.id(), 500, "1234____"));
        dataSet.push(new HouseChestStorage(3, configuration.id() + 1, 500, "1234____"));
        init();

        GameChest chest = service.get(10340, 150);

        assertEquals(1, chest.id());
        assertSame(houseService.get(66), chest.house());
        assertEquals(10340, chest.position().map());
        assertEquals(150, chest.position().cell());
        assertFalse(chest.locked());

        assertTrue(service.get(10340, 160).locked());
        assertTrue(service.get(10340, 160).checkCode("1234____"));
        assertFalse(service.get(10340, 160).checkCode("1111____"));
        assertFalse(service.get(10342, 150).locked());

        assertNull(service.get(10340, 151));
        assertEquals(2, service.byMap(10340).size());
        assertEquals(1, service.byMap(10342).size());
        assertTrue(service.byMap(10300).isEmpty());
        assertEquals(2, service.byHouse(houseService.get(66)).size());
        assertTrue(service.byHouse(houseService.get(68)).isEmpty());
    }

    @Test
    void packets() {
        dataSet.push(new HouseChestStorage(2, configuration.id(), 0, "1234____"));
        init();

        assertEquals(
            Arrays.asList("sX10340_150|0", "sX10340_160|1"),
            service.packets(10340).stream().map(Object::toString).collect(Collectors.toList())
        );
        assertTrue(service.packets(10300).isEmpty());
    }

    @Test
    void canOpenWithoutCode() {
        dataSet.push(new HouseChestStorage(2, configuration.id(), 0, "1234____"));
        init();

        assertTrue(service.canOpenWithoutCode(service.get(10340, 150), player));
        assertFalse(service.canOpenWithoutCode(service.get(10340, 160), player));

        ownHouse();

        assertTrue(service.canOpenWithoutCode(service.get(10340, 160), player));
    }

    @Test
    void openHouseWithoutOwner() {
        init();

        assertFalse(service.open(service.get(10340, 150), player));
        assertFalse(player.interactions().busy());
    }

    @Test
    void open() {
        ownHouse();

        GameChest chest = service.get(10340, 150);

        assertTrue(service.open(chest, player));
        assertTrue(player.interactions().busy());
        assertInstanceOf(ExchangeDialog.class, player.interactions().get(ExchangeDialog.class));
        assertSame(player, chest.user());

        requestStack.assertAll(new ExchangeCreated(ExchangeType.BANK), "EL;G0");
    }

    @Test
    void openAlreadyUsed() throws Exception {
        ownHouse();

        GameChest chest = service.get(10340, 150);
        ExplorationPlayer other = makeOtherExplorationPlayer();

        assertTrue(service.open(chest, other));
        requestStack.clear();

        assertFalse(service.open(chest, player));
        assertFalse(player.interactions().busy());
        requestStack.assertLast(PropertyError.storageAlreadyUsed());
    }

    @Test
    void storeAndRetrieveKamasAndItems() {
        ownHouse();

        GameChest chest = service.get(10340, 150);
        ItemEntry entry = player.inventory().add(itemService.create(39), 5);

        service.open(chest, player);

        ExchangeDialog dialog = player.interactions().get(ExchangeDialog.class);

        dialog.kamas(1000);
        dialog.item(entry.id(), 3);
        dialog.leave();

        assertFalse(player.interactions().busy());
        assertNull(chest.user());
        assertEquals(14225, player.inventory().kamas());
        assertEquals(2, entry.quantity());
        assertEquals(1000, container.get(HouseChestStorageRepository.class).get(chest.storage()).kamas());
        assertEquals(1, container.get(HouseChestItemRepository.class).byChest(chest.storage()).size());
        assertEquals(3, container.get(HouseChestItemRepository.class).byChest(chest.storage()).iterator().next().quantity());

        // Reload the chest
        init();
        chest = service.get(10340, 150);
        requestStack.clear();

        service.open(chest, player);
        dialog = player.interactions().get(ExchangeDialog.class);

        dialog.kamas(-400);
        dialog.item(1, -3);
        dialog.leave();

        assertEquals(14625, player.inventory().kamas());
        assertEquals(600, container.get(HouseChestStorageRepository.class).get(chest.storage()).kamas());
        assertTrue(container.get(HouseChestItemRepository.class).byChest(chest.storage()).isEmpty());
    }

    @Test
    void publicChest() throws Exception {
        dataSet.pushHouseChest(new fr.quatrevieux.araknemu.data.world.entity.environment.HouseChest(20, fr.quatrevieux.araknemu.data.world.entity.environment.HouseChest.NO_HOUSE, new fr.quatrevieux.araknemu.data.value.Position(10340, 300)));
        init();

        GameChest chest = service.get(10340, 300);
        ExplorationPlayer other = makeOtherExplorationPlayer();

        assertTrue(chest.isPublic());
        assertNull(chest.house());
        assertFalse(service.get(10340, 150).isPublic());
        assertTrue(service.canOpenWithoutCode(chest, player));
        assertFalse(service.forbidden(chest, player));
        assertFalse(service.lock(chest, player, "1234"));
        assertEquals(2, service.packets(10340).size()); // Only the house chests

        // Stored by a player
        ItemEntry entry = player.inventory().add(itemService.create(39), 5);

        assertTrue(service.open(chest, player));
        assertFalse(service.open(chest, other));

        ExchangeDialog dialog = player.interactions().get(ExchangeDialog.class);
        dialog.kamas(1000);
        dialog.item(entry.id(), 3);
        dialog.leave();

        // Retrieved by another player, after a reload
        init();
        chest = service.get(10340, 300);
        final long kamas = other.inventory().kamas();

        assertTrue(service.open(chest, other));
        dialog = other.interactions().get(ExchangeDialog.class);
        dialog.kamas(-1000);
        dialog.item(1, -3);
        dialog.leave();

        assertEquals(kamas + 1000, other.inventory().kamas());
        assertEquals(3, other.inventory().stream().filter(item -> item.templateId() == 39).mapToInt(ItemEntry::quantity).sum());
        assertEquals(0, container.get(HouseChestStorageRepository.class).get(chest.storage()).kamas());
        assertTrue(container.get(HouseChestItemRepository.class).byChest(chest.storage()).isEmpty());
    }

    @Test
    void capacity() {
        setConfigValue("economy.houseChest.maxItems", "2");
        ownHouse();

        ItemEntry first = player.inventory().add(itemService.create(39), 5);
        ItemEntry second = player.inventory().add(itemService.create(40), 1);
        ItemEntry third = player.inventory().add(itemService.create(2425), 1);

        service.open(service.get(10340, 150), player);

        ExchangeDialog dialog = player.interactions().get(ExchangeDialog.class);

        dialog.item(first.id(), 2);
        dialog.item(second.id(), 1);
        requestStack.clear();

        dialog.item(third.id(), 1);
        requestStack.assertLast(new StorageMovementError());
        assertEquals(1, third.quantity());

        // Stacked on a stored item
        dialog.item(first.id(), 2);
        assertEquals(1, first.quantity());
    }

    @Test
    void lock() {
        ownHouse();

        GameChest chest = service.get(10340, 150);

        assertTrue(service.lock(chest, player, "1234____"));
        assertTrue(chest.locked());
        assertTrue(chest.checkCode("1234____"));
        assertEquals("1234____", container.get(HouseChestStorageRepository.class).get(chest.storage()).lockCode());

        assertTrue(service.lock(chest, player, HouseService.NO_CODE));
        assertFalse(chest.locked());
        assertEquals("", container.get(HouseChestStorageRepository.class).get(chest.storage()).lockCode());
    }

    @Test
    void lockInvalid() {
        init();

        GameChest chest = service.get(10340, 150);

        assertFalse(service.lock(chest, player, "1234____"));

        ownHouse();
        chest = service.get(10340, 150);

        assertFalse(service.lock(chest, player, ""));
        assertFalse(service.lock(chest, player, "123456789"));
        assertFalse(chest.locked());
    }

    @Test
    void houseSoldShouldMoveContentToSellerBank() throws Exception {
        dataSet.push(new Account(-1, "toto", "", "bob"));
        Account seller = dataSet.push(new Account(-1, "seller", "", "Seller"));

        dataSet.push(new HouseOwner(66, configuration.id(), seller.id(), 1000, ""));
        dataSet.push(new HouseChestStorage(1, configuration.id(), 300, "1234____"));
        dataSet.push(new HouseChestStorage(2, configuration.id(), 200, ""));
        dataSet.push(new HouseChestItem(1, configuration.id(), 1, 39, new ArrayList<>(), 3));
        dataSet.push(new HouseChestItem(2, configuration.id(), 1, 40, new ArrayList<>(), 1));
        init();

        assertEquals(HouseService.PurchaseResult.SUCCESS, houseService.buy(houseService.get(66), player.player(), 1000));

        for (GameChest chest : service.byHouse(houseService.get(66))) {
            assertFalse(chest.locked());
            assertEquals(0, container.get(HouseChestStorageRepository.class).get(chest.storage()).kamas());
            assertTrue(container.get(HouseChestItemRepository.class).byChest(chest.storage()).isEmpty());
        }

        AccountBank bank = container.get(AccountBankRepository.class).get(new AccountBank(seller.id(), configuration.id(), 0));
        Collection<BankItem> items = container.get(BankItemRepository.class).byBank(bank);

        assertEquals(1500, bank.kamas());
        assertEquals(2, items.size());
        assertEquals(
            Arrays.asList(39, 40),
            items.stream().map(BankItem::itemTemplateId).sorted().collect(Collectors.toList())
        );
    }

    @Test
    void houseSoldShouldCloseOpenedChest() throws Exception {
        ownHouse();

        GameChest chest = service.get(10340, 150);

        service.open(chest, player);
        container.get(ListenerAggregate.class).dispatch(new HouseSold(houseService.get(66), player.account().id()));

        assertFalse(player.interactions().busy());
        assertNull(chest.user());
    }
}
