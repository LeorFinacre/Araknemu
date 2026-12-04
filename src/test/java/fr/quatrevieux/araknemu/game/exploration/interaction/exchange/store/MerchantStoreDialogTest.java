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

package fr.quatrevieux.araknemu.game.exploration.interaction.exchange.store;

import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.exchange.ExchangeType;
import fr.quatrevieux.araknemu.game.exploration.merchant.GameMerchant;
import fr.quatrevieux.araknemu.game.exploration.merchant.MerchantService;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.player.store.PlayerStoreService;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeCreated;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeLeaved;
import fr.quatrevieux.araknemu.network.game.out.exchange.store.ItemBought;
import fr.quatrevieux.araknemu.network.game.out.exchange.store.PlayerStoreItemMovement;
import fr.quatrevieux.araknemu.network.game.out.exchange.store.PlayerStoreList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MerchantStoreDialogTest extends GameBaseCase {
    private ExplorationPlayer buyer;
    private GameMerchant merchant;
    private MerchantStoreDialog dialog;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushItemTemplates();
        buyer = explorationPlayer();

        ExplorationPlayer seller = makeOtherExplorationPlayer();
        seller.changeMap(buyer.map(), 250);
        seller.inventory().addKamas(1000);
        container.get(PlayerStoreService.class).load(seller.id()).add(container.get(ItemService.class).create(40), 5, 100);
        container.get(MerchantService.class).start(seller);
        merchant = container.get(MerchantService.class).get(seller.id());

        dialog = new MerchantStoreDialog(buyer, merchant);
        requestStack.clear();
    }

    @Test
    void start() {
        buyer.interactions().start(dialog);

        assertTrue(merchant.customers().contains(dialog));
        assertSame(merchant, dialog.merchant());
        requestStack.assertAll(
            new ExchangeCreated(ExchangeType.PLAYER_STORE_BUY, merchant),
            new PlayerStoreList(merchant.store().entries())
        );
    }

    @Test
    void leave() {
        buyer.interactions().start(dialog);
        requestStack.clear();

        dialog.leave();

        assertFalse(merchant.customers().contains(dialog));
        assertFalse(buyer.interactions().interacting());
        requestStack.assertLast(ExchangeLeaved.accepted());
    }

    @Test
    void stop() {
        buyer.interactions().start(dialog);

        buyer.interactions().stop();

        assertFalse(merchant.customers().contains(dialog));
        assertFalse(buyer.interactions().interacting());
    }

    @Test
    void buySuccess() {
        buyer.interactions().start(dialog);
        requestStack.clear();

        dialog.buy(1, 2);

        assertEquals(3, merchant.store().get(1).quantity());
        requestStack.assertOne(PlayerStoreItemMovement.updated(merchant.store().get(1)));
        requestStack.assertLast(ItemBought.success());
    }

    @Test
    void buyFailed() {
        buyer.interactions().start(dialog);
        requestStack.clear();

        dialog.buy(404, 2);

        requestStack.assertLast(ItemBought.failed());
    }
}
