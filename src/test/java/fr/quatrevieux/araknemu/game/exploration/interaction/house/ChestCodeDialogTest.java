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

package fr.quatrevieux.araknemu.game.exploration.interaction.house;

import fr.quatrevieux.araknemu.data.living.entity.account.Account;
import fr.quatrevieux.araknemu.data.living.entity.account.HouseChestItem;
import fr.quatrevieux.araknemu.data.living.entity.account.HouseChestStorage;
import fr.quatrevieux.araknemu.data.living.entity.account.HouseOwner;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.house.HouseService;
import fr.quatrevieux.araknemu.game.exploration.house.chest.ChestService;
import fr.quatrevieux.araknemu.game.exploration.house.chest.GameChest;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.ExchangeDialog;
import fr.quatrevieux.araknemu.network.game.in.house.LeaveKeyCode;
import fr.quatrevieux.araknemu.network.game.in.house.SendKeyCode;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChestCodeDialogTest extends GameBaseCase {
    private ChestService service;
    private ExplorationPlayer player;
    private GameChest chest;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet
            .pushHouses()
            .pushHouseChests()
            .use(HouseChestItem.class)
            .use(Account.class)
        ;
        dataSet.push(new HouseOwner(66, configuration.id(), 1, 0, ""));
        dataSet.push(new HouseChestStorage(1, configuration.id(), 0, "1234____"));

        container.get(HouseService.class).init(container.get(Logger.class));
        service = container.get(ChestService.class);
        service.init(container.get(Logger.class));

        player = explorationPlayer();
        chest = service.get(10340, 150);
        requestStack.clear();
    }

    @Test
    void startAndStop() {
        ChestCodeDialog dialog = new ChestCodeDialog(player, chest, service, HouseCodeDialog.Mode.UNLOCK);

        assertSame(dialog, dialog.start());
        assertSame(chest, dialog.chest());
        assertEquals(HouseCodeDialog.Mode.UNLOCK, dialog.mode());
        requestStack.assertLast("KCK0|8");

        dialog.stop();
        requestStack.assertLast("KV");

        new ChestCodeDialog(player, chest, service, HouseCodeDialog.Mode.CHANGE).start();
        requestStack.assertLast("KCK1|8");
    }

    @Test
    void submitUnlockBadCode() {
        player.interactions().start(new ChestCodeDialog(player, chest, service, HouseCodeDialog.Mode.UNLOCK));
        player.interactions().get(ChestCodeDialog.class).submit("1111____");

        assertFalse(player.interactions().busy());
        requestStack.assertLast("KKE");
    }

    @Test
    void submitUnlockValidCode() {
        player.interactions().start(new ChestCodeDialog(player, chest, service, HouseCodeDialog.Mode.UNLOCK));
        player.interactions().get(ChestCodeDialog.class).submit("1234____");

        assertTrue(player.interactions().is(ExchangeDialog.class));
        assertSame(player, chest.user());
    }

    @Test
    void keyCodeHandlers() throws Exception {
        player.interactions().start(new ChestCodeDialog(player, chest, service, HouseCodeDialog.Mode.UNLOCK));
        handlePacket(new SendKeyCode(0, "1234____"));

        assertTrue(player.interactions().is(ExchangeDialog.class));
        player.interactions().stop();

        player.interactions().start(new ChestCodeDialog(player, chest, service, HouseCodeDialog.Mode.UNLOCK));
        handlePacket(new LeaveKeyCode());

        assertFalse(player.interactions().busy());
        requestStack.assertLast("KV");
    }

    @Test
    void submitChange() {
        player.interactions().start(new ChestCodeDialog(player, chest, service, HouseCodeDialog.Mode.CHANGE));
        player.interactions().get(ChestCodeDialog.class).submit("5678____");

        assertFalse(player.interactions().busy());
        assertTrue(chest.checkCode("5678____"));
        requestStack.assertOne("KKK");
        assertEquals("sX10340_150|1", service.packets(10340).iterator().next().toString());
    }
}
