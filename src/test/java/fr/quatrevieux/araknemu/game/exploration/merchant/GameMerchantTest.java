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

import java.util.concurrent.atomic.AtomicReference;
import fr.quatrevieux.araknemu.game.exploration.exchange.event.StoreItemsBought;
import fr.quatrevieux.araknemu.core.event.SimpleListener;
import fr.quatrevieux.araknemu.data.living.entity.player.Merchant;
import fr.quatrevieux.araknemu.data.living.repository.player.MerchantRepository;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.creature.Operation;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.store.MerchantStoreDialog;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.player.store.PlayerStoreService;
import fr.quatrevieux.araknemu.game.world.creature.Sprite;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeLeaved;
import fr.quatrevieux.araknemu.network.game.out.exchange.store.PlayerStoreItemMovement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameMerchantTest extends GameBaseCase {
    private MerchantService service;
    private ExplorationPlayer seller;
    private ExplorationPlayer buyer;
    private GameMerchant merchant;
    private ExplorationMap map;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushItemTemplates();
        service = container.get(MerchantService.class);
        buyer = explorationPlayer();
        map = buyer.map();
        seller = makeOtherExplorationPlayer();
        seller.changeMap(map, 250);

        container.get(PlayerStoreService.class).load(seller.id()).add(container.get(ItemService.class).create(40), 5, 100);
        container.get(PlayerStoreService.class).load(seller.id()).add(container.get(ItemService.class).create(39), 1, 1000);
        seller.inventory().addKamas(1000);
        service.start(seller);
        merchant = service.get(seller.id());

        buyer.inventory().removeKamas(buyer.inventory().kamas());
        buyer.inventory().addKamas(1500);
        requestStack.clear();
    }

    @Test
    void values() {
        assertEquals(Sprite.Type.OFFLINE_CHARACTER.toSpriteId(seller.id()), merchant.id());
        assertEquals(seller.id(), merchant.playerId());
        assertInstanceOf(MerchantSprite.class, merchant.sprite());
        assertSame(map, merchant.map());
        assertEquals(seller.cell().id(), merchant.cell().id());
        assertEquals(seller.orientation(), merchant.orientation());
        assertEquals(2, merchant.store().size());
        assertTrue(merchant.customers().isEmpty());
    }

    @Test
    void apply() {
        assertSame(merchant, merchant.apply(new Operation<GameMerchant>() {
            @Override
            public GameMerchant onMerchant(GameMerchant merchant) {
                return merchant;
            }
        }));
    }

    @Test
    void buyPartial() throws Exception {
        MerchantStoreDialog customer = new MerchantStoreDialog(buyer, merchant);
        merchant.addCustomer(customer);

        merchant.buy(buyer, 1, 3);

        assertEquals(1200, buyer.inventory().kamas());
        assertEquals(3, buyer.inventory().stream().filter(entry -> entry.templateId() == 40).findFirst().get().quantity());
        assertEquals(2, merchant.store().get(1).quantity());
        assertEquals(300, container.get(MerchantRepository.class).get(new Merchant(seller.id())).earnedKamas());

        requestStack.assertLast(PlayerStoreItemMovement.updated(merchant.store().get(1)));
    }

    @Test
    void buyWholeEntry() throws Exception {
        MerchantStoreDialog customer = new MerchantStoreDialog(buyer, merchant);
        merchant.addCustomer(customer);

        merchant.buy(buyer, 2, 1);

        assertEquals(500, buyer.inventory().kamas());
        assertNull(merchant.store().get(2));
        assertSame(merchant, map.creature(merchant.id()));
        requestStack.assertLast(PlayerStoreItemMovement.removed(2));
    }

    @Test
    void buyLastItemShouldRemoveMerchantFromMap() throws Exception {
        buyer.inventory().addKamas(10000);
        buyer.interactions().start(new MerchantStoreDialog(buyer, merchant));

        merchant.buy(buyer, 1, 5);
        merchant.buy(buyer, 2, 1);

        assertTrue(merchant.store().isEmpty());
        assertNull(merchant.map());
        assertFalse(map.creatures().contains(merchant));
        assertNull(service.get(seller.id()));
        assertFalse(buyer.interactions().interacting());
        assertTrue(merchant.customers().isEmpty());

        // The merchant entity is kept to give the earned kamas on next login
        assertEquals(1500, container.get(MerchantRepository.class).get(new Merchant(seller.id())).earnedKamas());
        requestStack.assertOne(ExchangeLeaved.accepted());

        assertThrows(IllegalStateException.class, () -> merchant.addCustomer(new MerchantStoreDialog(buyer, merchant)));
    }

    @Test
    void buyErrors() {
        buyer.inventory().removeKamas(1100);

        assertThrows(IllegalArgumentException.class, () -> merchant.buy(buyer, 404, 1));
        assertThrows(IllegalArgumentException.class, () -> merchant.buy(buyer, 1, 0));
        assertThrows(IllegalArgumentException.class, () -> merchant.buy(buyer, 1, 6));
        assertThrows(IllegalArgumentException.class, () -> merchant.buy(buyer, 1, 5)); // Not enough kamas

        assertEquals(400, buyer.inventory().kamas());
        assertEquals(5, merchant.store().get(1).quantity());
    }

    @Test
    void customers() {
        MerchantStoreDialog customer = new MerchantStoreDialog(buyer, merchant);

        merchant.addCustomer(customer);
        assertEquals(1, merchant.customers().size());

        merchant.removeCustomer(customer);
        assertTrue(merchant.customers().isEmpty());
    }

    @Test
    void buyShouldDispatchEvent() throws Exception {
        AtomicReference<StoreItemsBought> ref = new AtomicReference<>();
        buyer.player().dispatcher().add(new SimpleListener<>(StoreItemsBought.class, ref::set));

        merchant.buy(buyer, 1, 3);

        assertEquals("merchant " + seller.player().name() + " (" + seller.id() + ")", ref.get().seller());
        assertEquals(300, ref.get().price());
        assertEquals(3, ref.get().items().values().iterator().next());
        assertEquals(40, ref.get().items().keySet().iterator().next().template().id());
    }
}
