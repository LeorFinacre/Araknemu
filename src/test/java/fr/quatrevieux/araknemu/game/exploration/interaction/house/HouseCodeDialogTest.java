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
import fr.quatrevieux.araknemu.data.living.entity.account.HouseOwner;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.house.HouseService;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HouseCodeDialogTest extends GameBaseCase {
    private HouseService service;
    private ExplorationPlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushHouses().use(HouseOwner.class).use(Account.class);

        service = container.get(HouseService.class);
        player = explorationPlayer();
    }

    private HouseCodeDialog start(int houseId, HouseCodeDialog.Mode mode) {
        service.init(container.get(Logger.class));

        HouseCodeDialog dialog = new HouseCodeDialog(player, service.get(houseId), service, mode);
        player.interactions().start(dialog);
        requestStack.clear();

        return dialog;
    }

    @Test
    void startUnlock() {
        service.init(container.get(Logger.class));
        requestStack.clear();

        HouseCodeDialog dialog = new HouseCodeDialog(player, service.get(66), service, HouseCodeDialog.Mode.UNLOCK);
        player.interactions().start(dialog);

        requestStack.assertLast("KCK0|8");
        assertSame(service.get(66), dialog.house());
        assertEquals(HouseCodeDialog.Mode.UNLOCK, dialog.mode());
    }

    @Test
    void startChange() {
        service.init(container.get(Logger.class));
        requestStack.clear();

        player.interactions().start(new HouseCodeDialog(player, service.get(66), service, HouseCodeDialog.Mode.CHANGE));

        requestStack.assertLast("KCK1|8");
    }

    @Test
    void stop() {
        HouseCodeDialog dialog = start(66, HouseCodeDialog.Mode.UNLOCK);

        dialog.stop();

        requestStack.assertLast("KV");
    }

    @Test
    void unlockWithValidCode() {
        dataSet.push(new HouseOwner(66, configuration.id(), 404, 0, "1234____"));
        HouseCodeDialog dialog = start(66, HouseCodeDialog.Mode.UNLOCK);

        dialog.submit("1234____");

        assertFalse(player.interactions().interacting());
        assertEquals(new Position(10340, 200), player.position());
    }

    @Test
    void unlockWithInvalidCode() {
        dataSet.push(new HouseOwner(66, configuration.id(), 404, 0, "1234____"));
        HouseCodeDialog dialog = start(66, HouseCodeDialog.Mode.UNLOCK);

        dialog.submit("4321____");

        assertFalse(player.interactions().interacting());
        assertEquals(new Position(10300, 279), player.position());
        requestStack.assertAll("KV", "KKE");
    }

    @Test
    void unlockNotLockedHouse() {
        HouseCodeDialog dialog = start(66, HouseCodeDialog.Mode.UNLOCK);

        dialog.submit("-");

        assertEquals(new Position(10340, 200), player.position());
    }

    @Test
    void changeCode() {
        dataSet.push(new HouseOwner(66, configuration.id(), 1, 0, ""));
        HouseCodeDialog dialog = start(66, HouseCodeDialog.Mode.CHANGE);

        dialog.submit("1234____");

        assertFalse(player.interactions().interacting());
        assertTrue(service.get(66).checkCode("1234____"));
        assertTrue(requestStack.channel.getMessages().stream().anyMatch(packet -> packet.toString().equals("KKK")));
    }

    @Test
    void changeCodeNotOwner() {
        dataSet.push(new HouseOwner(66, configuration.id(), 404, 0, ""));
        HouseCodeDialog dialog = start(66, HouseCodeDialog.Mode.CHANGE);

        dialog.submit("1234____");

        assertFalse(service.get(66).locked());
        requestStack.assertAll("KV", "KKE");
    }
}
