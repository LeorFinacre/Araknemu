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

package fr.quatrevieux.araknemu.game.handler.house;

import fr.quatrevieux.araknemu.data.living.entity.account.Account;
import fr.quatrevieux.araknemu.data.living.entity.account.AccountBank;
import fr.quatrevieux.araknemu.data.living.entity.account.BankItem;
import fr.quatrevieux.araknemu.data.living.entity.account.HouseOwner;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.house.HouseService;
import fr.quatrevieux.araknemu.game.exploration.interaction.house.HouseCodeDialog;
import fr.quatrevieux.araknemu.game.exploration.interaction.house.HouseSaleDialog;
import fr.quatrevieux.araknemu.network.game.in.house.BuyHouse;
import fr.quatrevieux.araknemu.network.game.in.house.LeaveHouseSale;
import fr.quatrevieux.araknemu.network.game.in.house.LeaveKeyCode;
import fr.quatrevieux.araknemu.network.game.in.house.SellHouse;
import fr.quatrevieux.araknemu.network.game.in.house.SendKeyCode;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HouseHandlersTest extends GameBaseCase {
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
    }

    @Test
    void buyHouse() throws Exception {
        service.init(container.get(Logger.class));
        player.interactions().start(new HouseSaleDialog(player, service.get(66), service));

        handlePacket(new BuyHouse(1000));

        assertTrue(service.get(66).ownedBy(1));
        assertFalse(player.interactions().interacting());
    }

    @Test
    void sellHouse() throws Exception {
        dataSet.push(new HouseOwner(66, configuration.id(), 1, 0, ""));
        service.init(container.get(Logger.class));
        player.interactions().start(new HouseSaleDialog(player, service.get(66), service));

        handlePacket(new SellHouse(2500));

        assertEquals(2500, service.get(66).price());
        assertFalse(player.interactions().interacting());
    }

    @Test
    void closeHouseSale() throws Exception {
        service.init(container.get(Logger.class));
        player.interactions().start(new HouseSaleDialog(player, service.get(66), service));
        requestStack.clear();

        handlePacket(new LeaveHouseSale());

        requestStack.assertLast("hV");
        assertFalse(player.interactions().interacting());
    }

    @Test
    void closeHouseSaleAlreadyClosed() throws Exception {
        requestStack.clear();

        handlePacket(new LeaveHouseSale());

        requestStack.assertEmpty();
    }

    @Test
    void sendKeyCode() throws Exception {
        dataSet.push(new HouseOwner(66, configuration.id(), 404, 0, "1234____"));
        service.init(container.get(Logger.class));
        player.interactions().start(new HouseCodeDialog(player, service.get(66), service, HouseCodeDialog.Mode.UNLOCK));

        handlePacket(new SendKeyCode(0, "1234____"));

        assertEquals(new Position(10340, 200), player.position());
        assertFalse(player.interactions().interacting());
    }

    @Test
    void closeKeyCode() throws Exception {
        service.init(container.get(Logger.class));
        player.interactions().start(new HouseCodeDialog(player, service.get(66), service, HouseCodeDialog.Mode.UNLOCK));
        requestStack.clear();

        handlePacket(new LeaveKeyCode());

        requestStack.assertLast("KV");
        assertFalse(player.interactions().interacting());
    }

    @Test
    void closeKeyCodeAlreadyClosed() throws Exception {
        requestStack.clear();

        handlePacket(new LeaveKeyCode());

        requestStack.assertEmpty();
    }
}
