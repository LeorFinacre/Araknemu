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

package fr.quatrevieux.araknemu.game.exploration.merchant;

import fr.arakne.utils.maps.constant.Direction;
import fr.arakne.utils.value.Colors;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.data.living.entity.player.Merchant;
import fr.quatrevieux.araknemu.data.living.repository.player.MerchantRepository;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.exploration.map.event.MapLoaded;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.listener.player.merchant.StopMerchantMode;
import fr.quatrevieux.araknemu.game.player.event.PlayerLoaded;
import fr.quatrevieux.araknemu.game.player.store.PlayerStore;
import fr.quatrevieux.araknemu.game.player.store.PlayerStoreService;
import fr.quatrevieux.araknemu.network.game.out.game.AddSprites;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MerchantServiceTest extends GameBaseCase {
    private MerchantService service;
    private PlayerStoreService storeService;
    private MerchantRepository repository;
    private ItemService itemService;
    private ExplorationPlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushItemTemplates();
        service = container.get(MerchantService.class);
        storeService = container.get(PlayerStoreService.class);
        repository = container.get(MerchantRepository.class);
        itemService = container.get(ItemService.class);
        player = explorationPlayer();
        player.inventory().removeKamas(player.inventory().kamas());
        player.inventory().addKamas(1000);
        requestStack.clear();
    }

    @Test
    void listeners() throws Exception {
        Listener[] listeners = service.listeners();

        assertEquals(MapLoaded.class, listeners[0].event());
        assertEquals(PlayerLoaded.class, listeners[1].event());
        assertEquals(fr.quatrevieux.araknemu.game.account.event.PlayerDeleted.class, listeners[2].event());

        listeners[1].on(new PlayerLoaded(player.player()));
        assertTrue(player.player().dispatcher().has(StopMerchantMode.class));
    }

    @Test
    void tax() {
        PlayerStore store = storeService.load(player.id());
        assertEquals(0, service.tax(store));

        store.add(itemService.create(40), 2, 100);
        assertEquals(1, service.tax(store));

        store.add(itemService.create(39), 1, 10000);
        assertEquals(11, service.tax(store));
    }

    @Test
    void prepareEmptyStore() {
        assertReason(MerchantModeException.Reason.EMPTY_STORE, () -> service.prepare(player));
    }

    @Test
    void prepareNotEnoughKamas() throws Exception {
        setConfigValue("economy.merchant.taxRate", "0.5");
        storeService.load(player.id()).add(itemService.create(40), 1, 100000);

        assertReason(MerchantModeException.Reason.NOT_ENOUGH_KAMAS, () -> service.prepare(player));
    }

    @Test
    void prepareTooManyMerchants() throws Exception {
        setConfigValue("economy.merchant.maxPerMap", "1");

        ExplorationPlayer other = otherMerchantCandidate(250);
        service.start(other);

        storeService.load(player.id()).add(itemService.create(40), 1, 10);

        assertReason(MerchantModeException.Reason.TOO_MANY_MERCHANTS, () -> service.prepare(player));
    }

    @Test
    void prepareCellAlreadyUsedByMerchant() throws Exception {
        ExplorationPlayer other = otherMerchantCandidate(player.cell().id());
        service.start(other);

        storeService.load(player.id()).add(itemService.create(40), 1, 10);

        assertReason(MerchantModeException.Reason.NOT_ALLOWED, () -> service.prepare(player));
    }

    @Test
    void prepareAlreadyMerchant() {
        repository.add(new Merchant(player.id()));
        storeService.load(player.id()).add(itemService.create(40), 1, 10);

        assertReason(MerchantModeException.Reason.NOT_ALLOWED, () -> service.prepare(player));
    }

    @Test
    void prepareWithDishonor() {
        storeService.load(player.id()).add(itemService.create(40), 1, 10);
        player.player().properties().alignment().change(fr.quatrevieux.araknemu.data.constant.Alignment.BONTARIAN);
        player.player().properties().alignment().addDishonor(4);

        assertReason(MerchantModeException.Reason.DISHONORED, () -> service.prepare(player));

        // Below the sanction, the merchant mode is allowed
        player.player().properties().alignment().removeDishonor(1);
        assertEquals(1, service.prepare(player).size());
    }

    @Test
    void prepareSuccess() {
        storeService.load(player.id()).add(itemService.create(40), 2, 10);

        PlayerStore store = service.prepare(player);

        assertEquals(1, store.size());
        assertEquals(20, store.totalPrice());
        assertNull(service.get(player.id()));
    }

    @Test
    void start() {
        storeService.load(player.id()).add(itemService.create(40), 2, 1000);
        ExplorationMap map = player.map();

        assertEquals(2, service.start(player));

        assertEquals(998, player.inventory().kamas());

        GameMerchant merchant = service.get(player.id());
        assertNotNull(merchant);
        assertSame(map, merchant.map());
        assertSame(merchant, map.creature(merchant.id()));
        assertEquals(player.cell().id(), merchant.cell().id());
        assertEquals(player.orientation(), merchant.orientation());
        assertEquals(1, merchant.store().size());

        Merchant entity = repository.get(new Merchant(player.id()));
        assertEquals(container.get(GameConfiguration.class).id(), entity.serverId());
        assertEquals(player.position(), entity.position());
        assertEquals(player.player().name(), entity.name());
        assertEquals(player.player().spriteInfo().gfxId(), entity.gfxId());
        assertEquals(0, entity.earnedKamas());

        requestStack.assertOne(new AddSprites(Collections.singleton(merchant.sprite())));
    }

    @Test
    void startShouldNotPayTheTaxIfTheMerchantCannotBeSaved() {
        MerchantRepository failingRepository = org.mockito.Mockito.spy(repository);
        org.mockito.Mockito.doThrow(new fr.quatrevieux.araknemu.core.dbal.repository.RepositoryException("error")).when(failingRepository).add(org.mockito.ArgumentMatchers.any(Merchant.class));
        service = new MerchantService(failingRepository, storeService, container.get(GameConfiguration.class));
        storeService.load(player.id()).add(itemService.create(40), 2, 1000);

        assertThrows(fr.quatrevieux.araknemu.core.dbal.repository.RepositoryException.class, () -> service.start(player));

        assertEquals(1000, player.inventory().kamas());
        assertNull(service.get(player.id()));
        assertFalse(player.map().creatures().stream().anyMatch(creature -> creature instanceof GameMerchant));
    }

    @Test
    void removeDeletedCharacter() {
        storeService.load(player.id()).add(itemService.create(40), 2, 1000);
        service.start(player);
        GameMerchant merchant = service.get(player.id());
        ExplorationMap map = merchant.map();

        service.removeDeletedCharacter(player.id());

        assertNull(service.get(player.id()));
        assertFalse(map.creatures().contains(merchant));
        assertFalse(repository.has(new Merchant(player.id())));
        assertEquals(1, storeService.load(player.id()).size());
    }

    @Test
    void removeDeletedCharacterMerchantNotLoaded() {
        repository.add(merchantEntity(5, 10540, 300));

        service.removeDeletedCharacter(5);

        assertFalse(repository.has(new Merchant(5)));
        service.removeDeletedCharacter(404); // Not a merchant : nothing happens
    }

    @Test
    void deletedCharacterListener() throws Exception {
        storeService.load(player.id()).add(itemService.create(40), 2, 1000);
        service.start(player);

        service.listeners()[2].on(new fr.quatrevieux.araknemu.game.account.event.PlayerDeleted(
            new fr.quatrevieux.araknemu.game.account.AccountCharacter(player.player().account(), new fr.quatrevieux.araknemu.data.living.entity.player.Player(player.id()))
        ));

        assertNull(service.get(player.id()));
        assertFalse(repository.has(new Merchant(player.id())));
    }

    @Test
    void stopWithoutMerchant() {
        requestStack.clear();

        service.stop(player.player());

        assertEquals(1000, player.inventory().kamas());
        requestStack.assertEmpty();
    }

    @Test
    void stopActiveMerchant() throws Exception {
        storeService.load(player.id()).add(itemService.create(40), 2, 1000);
        service.start(player);
        GameMerchant merchant = service.get(player.id());
        ExplorationMap map = merchant.map();

        ExplorationPlayer buyer = makeOtherExplorationPlayer();
        buyer.inventory().addKamas(5000);
        merchant.buy(buyer, 1, 1);
        requestStack.clear();

        service.stop(player.player());

        assertNull(service.get(player.id()));
        assertNull(merchant.map());
        assertFalse(map.creatures().contains(merchant));
        assertFalse(repository.has(new Merchant(player.id())));
        assertEquals(998 + 1000, player.inventory().kamas());
        assertEquals(1, storeService.load(player.id()).get(1).quantity());
        requestStack.assertLast(Information.kamasEarned(1000));
    }

    @Test
    void stopMerchantNotLoaded() {
        repository.add(merchantEntity(player.id(), 10540, 300));

        service.stop(player.player());

        assertFalse(repository.has(new Merchant(player.id())));
        assertEquals(1300, player.inventory().kamas());
        requestStack.assertLast(Information.kamasEarned(300));
    }

    @Test
    void stopWithoutEarnedKamas() {
        repository.add(merchantEntity(player.id(), 10540, 0));
        requestStack.clear();

        service.stop(player.player());

        assertFalse(repository.has(new Merchant(player.id())));
        assertEquals(1000, player.inventory().kamas());
        requestStack.assertEmpty();
    }

    @Test
    void mapLoadedShouldDisplayMerchants() {
        repository.add(merchantEntity(5, 10540, 0));
        repository.add(merchantEntity(6, 10540, 0));
        storeService.load(5).add(itemService.create(40), 2, 10);

        ExplorationMap map = container.get(ExplorationMapService.class).load(10540);

        GameMerchant merchant = service.get(5);
        assertNotNull(merchant);
        assertSame(map, merchant.map());
        assertSame(merchant, map.creature(merchant.id()));
        assertEquals(210, merchant.cell().id());

        // Empty store : not displayed
        assertNull(service.get(6));
        assertTrue(repository.has(new Merchant(6)));
    }

    private ExplorationPlayer otherMerchantCandidate(int cell) throws Exception {
        ExplorationPlayer other = makeOtherExplorationPlayer();
        other.changeMap(player.map(), cell);
        other.inventory().addKamas(1000);
        storeService.load(other.id()).add(itemService.create(40), 1, 10);

        return other;
    }

    private Merchant merchantEntity(int playerId, int mapId, long earnedKamas) {
        return new Merchant(playerId, container.get(GameConfiguration.class).id(), new Position(mapId, 210), Direction.EAST, "Bob", 10, "100x100", new Colors(-1, -1, -1), ",,,,", "", "", earnedKamas);
    }

    private void assertReason(MerchantModeException.Reason reason, Executable executable) {
        assertEquals(reason, assertThrows(MerchantModeException.class, executable).reason());
    }
}
