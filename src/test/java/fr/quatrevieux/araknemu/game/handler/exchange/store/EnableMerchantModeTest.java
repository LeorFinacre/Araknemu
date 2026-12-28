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

package fr.quatrevieux.araknemu.game.handler.exchange.store;

import fr.quatrevieux.araknemu.data.living.entity.player.Merchant;
import fr.quatrevieux.araknemu.data.living.repository.player.MerchantRepository;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.store.OrganizeStoreDialog;
import fr.quatrevieux.araknemu.game.exploration.merchant.MerchantService;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.player.store.PlayerStoreService;
import fr.quatrevieux.araknemu.network.game.in.exchange.store.StartMerchantMode;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EnableMerchantModeTest extends GameBaseCase {
    private ExplorationPlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushItemTemplates();
        player = explorationPlayer();
        requestStack.clear();
    }

    @Test
    void success() throws Exception {
        container.get(PlayerStoreService.class).load(player.id()).add(container.get(ItemService.class).create(40), 3, 1000);

        handlePacket(new StartMerchantMode());

        requestStack.assertOne(Information.kamasLost(3));
        assertNotNull(container.get(MerchantService.class).get(player.id()));
        assertTrue(container.get(MerchantRepository.class).has(new Merchant(player.id())));
        assertFalse(session.isAlive());
    }

    @Test
    void emptyStore() throws Exception {
        handlePacket(new StartMerchantMode());

        requestStack.assertLast(Error.merchantStoreEmpty());
        assertNull(container.get(MerchantService.class).get(player.id()));
        assertTrue(session.isAlive());
    }

    @Test
    void tooManyMerchants() throws Exception {
        setConfigValue("economy.merchant.maxPerMap", "1");

        ExplorationPlayer other = makeOtherExplorationPlayer();
        other.changeMap(player.map(), 250);
        container.get(PlayerStoreService.class).load(other.id()).add(container.get(ItemService.class).create(40), 1, 10);
        other.inventory().addKamas(10);
        container.get(MerchantService.class).start(other);

        container.get(PlayerStoreService.class).load(player.id()).add(container.get(ItemService.class).create(40), 3, 1000);
        requestStack.clear();

        handlePacket(new StartMerchantMode());

        requestStack.assertLast(Error.tooManyMerchantsOnMap(1));
    }

    @Test
    void notEnoughKamas() throws Exception {
        player.inventory().removeKamas(player.inventory().kamas());
        container.get(PlayerStoreService.class).load(player.id()).add(container.get(ItemService.class).create(40), 3, 1000);
        requestStack.clear();

        handlePacket(new StartMerchantMode());

        requestStack.assertLast(Error.cantPayMerchantTax());
    }

    @Test
    void dishonored() throws Exception {
        container.get(PlayerStoreService.class).load(player.id()).add(container.get(ItemService.class).create(40), 3, 1000);
        player.player().properties().alignment().change(fr.quatrevieux.araknemu.data.constant.Alignment.BRAKMARIAN);
        player.player().properties().alignment().addDishonor(4);
        requestStack.clear();

        handlePacket(new StartMerchantMode());

        requestStack.assertLast(Error.dishonored());
        assertTrue(session.isAlive());
    }

    @Test
    void busy() throws Exception {
        container.get(PlayerStoreService.class).load(player.id()).add(container.get(ItemService.class).create(40), 3, 1000);
        player.interactions().start(new OrganizeStoreDialog(player, container.get(PlayerStoreService.class).load(player.id())));
        requestStack.clear();

        handlePacket(new StartMerchantMode());

        requestStack.assertLast(Error.cantDoOnCurrentState());
        assertNull(container.get(MerchantService.class).get(player.id()));
    }
}
