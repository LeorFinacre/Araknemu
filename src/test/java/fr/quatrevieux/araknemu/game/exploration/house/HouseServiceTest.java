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

package fr.quatrevieux.araknemu.game.exploration.house;

import fr.quatrevieux.araknemu.data.living.entity.account.Account;
import fr.quatrevieux.araknemu.data.living.entity.account.AccountBank;
import fr.quatrevieux.araknemu.data.living.entity.account.BankItem;
import fr.quatrevieux.araknemu.data.living.entity.account.HouseOwner;
import fr.quatrevieux.araknemu.data.living.repository.account.AccountBankRepository;
import fr.quatrevieux.araknemu.data.living.repository.account.HouseOwnerRepository;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.listener.player.house.SendOwnedHouse;
import fr.quatrevieux.araknemu.game.player.event.GameJoined;
import fr.quatrevieux.araknemu.network.game.out.house.HouseList;
import fr.quatrevieux.araknemu.network.game.out.house.HouseLockState;
import fr.quatrevieux.araknemu.network.game.out.house.HouseProperties;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HouseServiceTest extends GameBaseCase {
    private HouseService service;
    private ExplorationPlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet
            .pushHouses()
            .use(HouseOwner.class)
            .use(Account.class)
            .use(AccountBank.class)
            .use(BankItem.class)
        ;

        service = container.get(HouseService.class);
        player = explorationPlayer();
        requestStack.clear();
    }

    /**
     * Push the account of the current player (id 1), and the account of another player
     */
    private Account pushSeller() throws Exception {
        dataSet.push(new Account(-1, "toto", "", "bob"));

        return dataSet.push(new Account(-1, "seller", "", "Seller"));
    }

    private void assertSent(Object... packets) {
        List<String> sent = requestStack.channel.getMessages().stream().map(Object::toString).collect(Collectors.toList());

        for (Object packet : packets) {
            assertTrue(sent.contains(packet.toString()), "Packet " + packet + " not found in " + sent);
        }
    }

    @Test
    void name() {
        assertEquals("house", service.name());
    }

    @Test
    void initWithoutOwner() {
        service.init(container.get(Logger.class));

        GameHouse house = service.get(66);

        assertEquals(66, house.id());
        assertFalse(house.owned());
        assertEquals("", house.ownerPseudo());
        assertTrue(house.forSale());
        assertEquals(1000, house.price());
        assertNull(service.get(404));
    }

    @Test
    void initWithOwners() throws Exception {
        Account seller = pushSeller();

        dataSet.push(new HouseOwner(66, configuration.id(), seller.id(), 1500, "1234____"));
        dataSet.push(new HouseOwner(67, configuration.id(), 404, 0, ""));
        dataSet.push(new HouseOwner(68, configuration.id() + 1, seller.id(), 0, ""));

        service.init(container.get(Logger.class));

        assertTrue(service.get(66).ownedBy(seller.id()));
        assertEquals("Seller", service.get(66).ownerPseudo());
        assertEquals(1500, service.get(66).price());
        assertTrue(service.get(66).locked());

        assertTrue(service.get(67).ownedBy(404));
        assertEquals(HouseService.UNKNOWN_OWNER, service.get(67).ownerPseudo());
        assertFalse(service.get(67).forSale());

        // Owned on another server
        assertFalse(service.get(68).owned());

        assertSame(service.get(66), service.byAccount(seller.id()));
        assertNull(service.byAccount(1));
    }

    @Test
    void byDoorAndByMap() {
        service.init(container.get(Logger.class));

        assertSame(service.get(66), service.byDoor(10300, 194));
        assertSame(service.get(67), service.byDoor(10300, 225));
        assertSame(service.get(67), service.byDoor(10540, 100));
        assertNull(service.byDoor(10300, 100));

        assertEquals(Arrays.asList(service.get(66), service.get(67)), new ArrayList<>(service.byMap(10300)));
        assertEquals(Arrays.asList(service.get(67), service.get(68)), new ArrayList<>(service.byMap(10540)));
        assertTrue(service.byMap(404).isEmpty());
    }

    @Test
    void packets() {
        service.init(container.get(Logger.class));

        List<String> packets = service.packets(10300).stream().map(Object::toString).collect(Collectors.toList());

        assertEquals(Arrays.asList("hP66|;1", "hX66|0", "hP67|;1", "hX67|0"), packets);
        assertTrue(service.packets(404).isEmpty());
    }

    @Test
    void buyWithoutOwner() {
        service.init(container.get(Logger.class));
        GameHouse house = service.get(66);

        assertEquals(HouseService.PurchaseResult.SUCCESS, service.buy(house, player.player(), 1000));

        assertEquals(14225, player.inventory().kamas());
        assertTrue(house.ownedBy(1));
        assertEquals("bob", house.ownerPseudo());
        assertFalse(house.forSale());
        assertSame(house, service.byAccount(1));

        HouseOwner saved = container.get(HouseOwnerRepository.class).get(new HouseOwner(66, configuration.id(), 0, 0, ""));
        assertEquals(1, saved.accountId());
        assertEquals(0, saved.salePrice());
        assertEquals("", saved.lockCode());

        assertSent(HouseList.owned(house), new HouseProperties(house), new HouseLockState(house));
    }

    @Test
    void buyFromOtherOwnerShouldCreditItsBank() throws Exception {
        Account seller = pushSeller();

        dataSet.push(new HouseOwner(66, configuration.id(), seller.id(), 1500, "1234____"));
        service.init(container.get(Logger.class));

        GameHouse house = service.get(66);

        assertEquals(HouseService.PurchaseResult.SUCCESS, service.buy(house, player.player(), 1500));

        assertEquals(13725, player.inventory().kamas());
        assertTrue(house.ownedBy(1));
        assertFalse(house.locked());
        assertNull(service.byAccount(seller.id()));
        assertEquals(1500, container.get(AccountBankRepository.class).get(new AccountBank(seller.id(), configuration.id(), 0)).kamas());
    }

    @Test
    void buyAlreadyOwnAHouse() {
        dataSet.push(new HouseOwner(67, configuration.id(), 1, 0, ""));
        service.init(container.get(Logger.class));

        assertEquals(HouseService.PurchaseResult.HOUSE_LIMIT_REACHED, service.buy(service.get(66), player.player(), 1000));
        assertFalse(service.get(66).owned());
        assertEquals(15225, player.inventory().kamas());
    }

    @Test
    void buyWrongPrice() {
        dataSet.push(new HouseOwner(67, configuration.id(), 404, 0, ""));
        service.init(container.get(Logger.class));

        assertEquals(HouseService.PurchaseResult.WRONG_PRICE, service.buy(service.get(66), player.player(), 500));
        assertEquals(HouseService.PurchaseResult.WRONG_PRICE, service.buy(service.get(67), player.player(), 0));
        assertFalse(service.get(66).owned());
        assertTrue(service.get(67).ownedBy(404));
        assertEquals(15225, player.inventory().kamas());
    }

    @Test
    void buyNotEnoughKamas() {
        service.init(container.get(Logger.class));
        player.inventory().removeKamas(15000);

        assertEquals(HouseService.PurchaseResult.NOT_ENOUGH_KAMAS, service.buy(service.get(66), player.player(), 1000));
        assertFalse(service.get(66).owned());
        assertEquals(225, player.inventory().kamas());
    }

    @Test
    void sell() {
        dataSet.push(new HouseOwner(66, configuration.id(), 1, 0, ""));
        service.init(container.get(Logger.class));
        GameHouse house = service.get(66);

        assertTrue(service.sell(house, player.player(), 2500));
        assertEquals(2500, house.price());
        assertEquals(2500, container.get(HouseOwnerRepository.class).get(new HouseOwner(66, configuration.id(), 0, 0, "")).salePrice());
        assertSent("hL+|66;0;1", "hP66|bob;1");

        assertTrue(service.sell(house, player.player(), 0));
        assertFalse(house.forSale());
        assertEquals(0, container.get(HouseOwnerRepository.class).get(new HouseOwner(66, configuration.id(), 0, 0, "")).salePrice());
    }

    @Test
    void sellNotOwner() {
        dataSet.push(new HouseOwner(67, configuration.id(), 404, 0, ""));
        service.init(container.get(Logger.class));

        assertFalse(service.sell(service.get(66), player.player(), 2500));
        assertFalse(service.sell(service.get(67), player.player(), 2500));
        assertFalse(service.get(67).forSale());
    }

    @Test
    void lock() {
        dataSet.push(new HouseOwner(66, configuration.id(), 1, 0, ""));
        service.init(container.get(Logger.class));
        GameHouse house = service.get(66);

        assertTrue(service.lock(house, player.player(), "1234____"));
        assertTrue(house.locked());
        assertTrue(house.checkCode("1234____"));
        assertFalse(house.checkCode("4321____"));
        assertEquals("1234____", container.get(HouseOwnerRepository.class).get(new HouseOwner(66, configuration.id(), 0, 0, "")).lockCode());
        assertSent("hL+|66;1;0", "hX66|1");

        assertTrue(service.lock(house, player.player(), HouseService.NO_CODE));
        assertFalse(house.locked());
        assertEquals("", container.get(HouseOwnerRepository.class).get(new HouseOwner(66, configuration.id(), 0, 0, "")).lockCode());
    }

    @Test
    void lockInvalid() {
        dataSet.push(new HouseOwner(66, configuration.id(), 1, 0, ""));
        dataSet.push(new HouseOwner(67, configuration.id(), 404, 0, ""));
        service.init(container.get(Logger.class));

        assertFalse(service.lock(service.get(66), player.player(), ""));
        assertFalse(service.lock(service.get(66), player.player(), "123456789"));
        assertFalse(service.lock(service.get(67), player.player(), "1234____"));
        assertFalse(service.lock(service.get(68), player.player(), "1234____"));
        assertFalse(service.get(66).locked());
        assertFalse(service.get(67).locked());
    }

    @Test
    void enter() {
        service.init(container.get(Logger.class));

        assertTrue(service.enter(player, service.get(66)));
        assertEquals(new Position(10340, 200), player.position());
    }

    @Test
    void indoorMaps() throws Exception {
        dataSet.pushHouse(new fr.quatrevieux.araknemu.data.world.entity.environment.House(90, new Position[] {new Position(10300, 100)}, new Position(10540, 200), 1000, new int[] {10540, 10300}));
        service.init(container.get(Logger.class));

        assertEquals(90, service.byIndoorMap(10300).id());
        assertEquals(90, service.byIndoorMap(10540).id());
        assertEquals(67, service.byIndoorMap(10342).id());
        assertNull(service.byIndoorMap(404));
        assertTrue(service.get(90).indoor(10300));
        assertTrue(service.get(67).indoor(10342));
        assertFalse(service.get(67).indoor(10300));
    }

    @Test
    void kick() throws Exception {
        dataSet.push(new HouseOwner(67, configuration.id(), player.account().id(), 0, ""));
        service.init(container.get(Logger.class));

        ExplorationPlayer visitor = makeOtherExplorationPlayer();
        player.changeMap(container.get(fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService.class).load(10342), 200);
        visitor.changeMap(player.map(), 210);

        assertFalse(service.kick(visitor, player));
        assertFalse(service.kick(player, player));
        assertTrue(service.kick(player, visitor));

        assertEquals(10300, visitor.position().map());
        assertTrue(visitor.cell().id() != 225);
        assertTrue(visitor.cell().walkable());
    }

    @Test
    void kickOutsideTheHouse() throws Exception {
        dataSet.push(new HouseOwner(67, configuration.id(), player.account().id(), 0, ""));
        service.init(container.get(Logger.class));

        ExplorationPlayer visitor = makeOtherExplorationPlayer();
        visitor.changeMap(player.map(), 210);

        assertFalse(service.kick(player, visitor));
    }

    @Test
    void hearth() throws Exception {
        service.init(container.get(Logger.class));

        assertFalse(service.hearth(player));
        requestStack.assertLast(new fr.quatrevieux.araknemu.network.game.out.info.Error(61));

        dataSet.push(new HouseOwner(67, configuration.id(), player.account().id(), 0, ""));
        service.init(container.get(Logger.class));

        assertTrue(service.hearth(player));
        assertEquals(new Position(10342, 200), player.position());
    }

    @Test
    void enterMapNotFound() throws Exception {
        dataSet.pushHouse(new fr.quatrevieux.araknemu.data.world.entity.environment.House(100, new Position[] {new Position(10300, 100)}, new Position(404, 100), 1000));
        service.init(container.get(Logger.class));

        assertFalse(service.enter(player, service.get(100)));
        assertEquals(10300, player.position().map());
    }

    @Test
    void sendOwnedHouseOnGameJoined() throws Exception {
        dataSet.push(new HouseOwner(66, configuration.id(), 1, 0, ""));
        service.init(container.get(Logger.class));

        assertTrue(player.player().dispatcher().has(SendOwnedHouse.class));

        player.player().dispatch(new GameJoined());
        requestStack.assertLast("hL+|66;0;0");
    }

    @Test
    void sendOwnedHouseOnGameJoinedWithoutHouse() throws Exception {
        service.init(container.get(Logger.class));

        player.player().dispatch(new GameJoined());
        requestStack.assertNotContainsPrefix("hL");
    }
}
