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

import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.store.OrganizeStoreDialog;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.player.store.PlayerStoreService;
import fr.quatrevieux.araknemu.network.game.in.exchange.store.AskMerchantMode;
import fr.quatrevieux.araknemu.network.game.out.exchange.store.MerchantModeTax;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SendMerchantModeTaxTest extends GameBaseCase {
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

        handlePacket(new AskMerchantMode());

        requestStack.assertLast(new MerchantModeTax(3000, 0.001, 3));
    }

    @Test
    void emptyStore() throws Exception {
        handlePacket(new AskMerchantMode());

        requestStack.assertLast(Error.merchantStoreEmpty());
    }

    @Test
    void busy() throws Exception {
        player.interactions().start(new OrganizeStoreDialog(player, container.get(PlayerStoreService.class).load(player.id())));
        requestStack.clear();

        handlePacket(new AskMerchantMode());

        requestStack.assertLast(Error.cantDoOnCurrentState());
    }
}
