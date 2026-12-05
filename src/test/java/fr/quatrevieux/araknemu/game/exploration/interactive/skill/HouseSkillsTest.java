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

package fr.quatrevieux.araknemu.game.exploration.interactive.skill;

import fr.quatrevieux.araknemu.data.living.entity.account.Account;
import fr.quatrevieux.araknemu.data.living.entity.account.HouseOwner;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.data.world.entity.environment.InteractiveObjectTemplate;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.house.HouseService;
import fr.quatrevieux.araknemu.game.exploration.interaction.house.HouseCodeDialog;
import fr.quatrevieux.araknemu.game.exploration.interaction.house.HouseSaleDialog;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObject;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HouseSkillsTest extends GameBaseCase {
    private ScheduledExecutorService executor;
    private HouseService service;
    private ExplorationPlayer player;
    private InteractiveObject door;
    private InteractiveObject otherObject;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushHouses().use(HouseOwner.class).use(Account.class);

        executor = Executors.newSingleThreadScheduledExecutor();
        service = container.get(HouseService.class);
        player = explorationPlayer();

        InteractiveObjectTemplate template = new InteractiveObjectTemplate(6700, "Porte", new int[] {81, 98, 108, 84, 100, 97}, 0, 0, 0);

        door = new InteractiveObject(player.map().get(194), template, executor);
        otherObject = new InteractiveObject(player.map().get(200), template, executor);
        requestStack.clear();
    }

    @Override
    @AfterEach
    public void tearDown() throws fr.quatrevieux.araknemu.core.di.ContainerException {
        executor.shutdownNow();
        super.tearDown();
    }

    @Test
    void instantSkill() {
        Skill skill = new EnterHouse(service);

        assertTrue(skill.instant());

        // Should do nothing
        skill.end(player, door);
        skill.cancel(player, door);
        requestStack.assertEmpty();
    }

    @Test
    void enterHouseNotLocked() {
        service.init(container.get(Logger.class));
        EnterHouse skill = new EnterHouse(service);

        assertEquals(84, skill.id());
        assertTrue(skill.start(player, door));
        assertEquals(new Position(10340, 200), player.position());
    }

    @Test
    void enterLockedHouseShouldAskCode() {
        dataSet.push(new HouseOwner(66, configuration.id(), 404, 0, "1234____"));
        service.init(container.get(Logger.class));

        assertTrue(new EnterHouse(service).start(player, door));
        assertTrue(player.interactions().is(HouseCodeDialog.class));
        assertEquals(HouseCodeDialog.Mode.UNLOCK, player.interactions().get(HouseCodeDialog.class).mode());
        assertEquals(10300, player.position().map());
        requestStack.assertLast("KCK0|8");
    }

    @Test
    void enterLockedHouseAsOwner() {
        dataSet.push(new HouseOwner(66, configuration.id(), 1, 0, "1234____"));
        service.init(container.get(Logger.class));

        assertTrue(new EnterHouse(service).start(player, door));
        assertEquals(new Position(10340, 200), player.position());
    }

    @Test
    void enterNotAHouseDoor() {
        service.init(container.get(Logger.class));

        assertFalse(new EnterHouse(service).start(player, otherObject));
        assertEquals(10300, player.position().map());
    }

    @Test
    void enterWhenBusy() {
        service.init(container.get(Logger.class));
        player.interactions().start(new HouseSaleDialog(player, service.get(67), service));

        assertFalse(new EnterHouse(service).start(player, door));
        assertEquals(10300, player.position().map());
    }

    @Test
    void lockHouse() {
        dataSet.push(new HouseOwner(66, configuration.id(), 1, 0, ""));
        service.init(container.get(Logger.class));
        LockHouse skill = new LockHouse(LockHouse.LOCK, service);

        assertEquals(81, skill.id());
        assertEquals(100, new LockHouse(LockHouse.UNLOCK, service).id());
        assertTrue(skill.start(player, door));
        assertTrue(player.interactions().is(HouseCodeDialog.class));
        assertEquals(HouseCodeDialog.Mode.CHANGE, player.interactions().get(HouseCodeDialog.class).mode());
        requestStack.assertLast("KCK1|8");
    }

    @Test
    void lockHouseNotOwner() {
        service.init(container.get(Logger.class));

        assertFalse(new LockHouse(LockHouse.LOCK, service).start(player, door));
        assertFalse(new LockHouse(LockHouse.LOCK, service).start(player, otherObject));
        assertFalse(player.interactions().interacting());
    }

    @Test
    void buyHouse() {
        service.init(container.get(Logger.class));
        ManageHouseSale skill = new ManageHouseSale(ManageHouseSale.BUY, service);

        assertEquals(97, skill.id());
        assertTrue(skill.start(player, door));
        assertTrue(player.interactions().is(HouseSaleDialog.class));
        requestStack.assertLast("hCK66|1000");
    }

    @Test
    void sellHouse() {
        dataSet.push(new HouseOwner(66, configuration.id(), 1, 0, ""));
        service.init(container.get(Logger.class));

        assertEquals(98, new ManageHouseSale(ManageHouseSale.SELL, service).id());
        assertEquals(108, new ManageHouseSale(ManageHouseSale.CHANGE_PRICE, service).id());
        assertTrue(new ManageHouseSale(ManageHouseSale.SELL, service).start(player, door));
        assertTrue(player.interactions().is(HouseSaleDialog.class));
        requestStack.assertLast("hCK66|0");
    }

    @Test
    void sellHouseNotOwner() {
        service.init(container.get(Logger.class));

        assertFalse(new ManageHouseSale(ManageHouseSale.SELL, service).start(player, door));
        assertFalse(new ManageHouseSale(ManageHouseSale.CHANGE_PRICE, service).start(player, door));
        assertFalse(new ManageHouseSale(ManageHouseSale.BUY, service).start(player, otherObject));
        assertFalse(player.interactions().interacting());
    }
}
