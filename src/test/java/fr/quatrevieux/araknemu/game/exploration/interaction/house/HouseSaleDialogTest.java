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
import fr.quatrevieux.araknemu.data.living.entity.account.AccountBank;
import fr.quatrevieux.araknemu.data.living.entity.account.BankItem;
import fr.quatrevieux.araknemu.data.living.entity.account.HouseOwner;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.house.HouseService;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import fr.quatrevieux.araknemu.network.game.out.info.PropertyError;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HouseSaleDialogTest extends GameBaseCase {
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

    private HouseSaleDialog start(int houseId) {
        service.init(container.get(Logger.class));

        HouseSaleDialog dialog = new HouseSaleDialog(player, service.get(houseId), service);
        player.interactions().start(dialog);
        requestStack.clear();

        return dialog;
    }

    private List<String> sent() {
        return requestStack.channel.getMessages().stream().map(Object::toString).collect(Collectors.toList());
    }

    @Test
    void start() {
        service.init(container.get(Logger.class));
        requestStack.clear();

        HouseSaleDialog dialog = new HouseSaleDialog(player, service.get(66), service);
        player.interactions().start(dialog);

        requestStack.assertLast("hCK66|1000");
        assertSame(service.get(66), dialog.house());
        assertTrue(player.interactions().is(HouseSaleDialog.class));
    }

    @Test
    void stop() {
        HouseSaleDialog dialog = start(66);

        dialog.stop();

        requestStack.assertLast("hV");
    }

    @Test
    void buySuccess() {
        HouseSaleDialog dialog = start(66);

        dialog.buy(1000);

        assertTrue(service.get(66).ownedBy(1));
        assertFalse(player.interactions().interacting());
        assertTrue(sent().contains("hBK66|1000"));
        requestStack.assertLast("hV");
    }

    @Test
    void buyAlreadyOwnAHouse() {
        dataSet.push(new HouseOwner(67, configuration.id(), 1, 0, ""));
        HouseSaleDialog dialog = start(66);

        dialog.buy(1000);

        assertFalse(service.get(66).owned());
        assertFalse(player.interactions().interacting());
        requestStack.assertAll(PropertyError.cantOwnMoreHouses(1), "hV");
    }

    @Test
    void buyWrongPrice() {
        HouseSaleDialog dialog = start(66);

        dialog.buy(500);

        assertFalse(service.get(66).owned());
        requestStack.assertAll("hBEC1000", "hV");
    }

    @Test
    void buyNotEnoughKamas() {
        player.inventory().removeKamas(15000);
        HouseSaleDialog dialog = start(66);

        dialog.buy(1000);

        assertFalse(service.get(66).owned());
        requestStack.assertAll(Error.notEnoughKamas(), "hV");
    }

    @Test
    void sellSuccess() {
        dataSet.push(new HouseOwner(66, configuration.id(), 1, 0, ""));
        HouseSaleDialog dialog = start(66);

        dialog.sell(2500);

        assertEquals(2500, service.get(66).price());
        assertFalse(player.interactions().interacting());
        assertTrue(sent().contains("hSK66|2500"));
        requestStack.assertLast("hV");
    }

    @Test
    void sellNotOwner() {
        HouseSaleDialog dialog = start(66);

        dialog.sell(2500);

        assertFalse(service.get(66).owned());
        assertFalse(player.interactions().interacting());
        requestStack.assertAll("hV");
    }
}
