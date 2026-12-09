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
import fr.quatrevieux.araknemu.data.living.entity.account.HouseChestItem;
import fr.quatrevieux.araknemu.data.living.entity.account.HouseChestStorage;
import fr.quatrevieux.araknemu.data.living.entity.account.HouseOwner;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.data.world.entity.environment.HouseChest;
import fr.quatrevieux.araknemu.data.world.entity.environment.InteractiveObjectTemplate;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.house.GuildHouseRight;
import fr.quatrevieux.araknemu.game.exploration.house.HouseService;
import fr.quatrevieux.araknemu.game.exploration.house.chest.ChestService;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.ExchangeDialog;
import fr.quatrevieux.araknemu.game.exploration.interaction.house.ChestCodeDialog;
import fr.quatrevieux.araknemu.game.exploration.interaction.house.HouseCodeDialog;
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

class ChestSkillsTest extends GameBaseCase {
    private ScheduledExecutorService executor;
    private ChestService service;
    private ExplorationPlayer player;
    private InteractiveObject chest;
    private InteractiveObject otherObject;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet
            .pushHouses()
            .use(HouseOwner.class)
            .use(HouseChestStorage.class)
            .use(HouseChestItem.class)
            .use(Account.class)
        ;
        dataSet.pushHouseChest(new HouseChest(10, 66, new Position(10300, 200)));

        executor = Executors.newSingleThreadScheduledExecutor();
        service = container.get(ChestService.class);
        player = explorationPlayer();

        InteractiveObjectTemplate template = new InteractiveObjectTemplate(7350, "Coffre", new int[] {105, 104, 106}, 0, 0, 0);

        chest = new InteractiveObject(player.map().get(200), template, executor);
        otherObject = new InteractiveObject(player.map().get(194), template, executor);
        requestStack.clear();
    }

    @Override
    @AfterEach
    public void tearDown() throws fr.quatrevieux.araknemu.core.di.ContainerException {
        executor.shutdownNow();
        super.tearDown();
    }

    private void init(int ownerAccountId, String chestCode) {
        if (ownerAccountId > 0) {
            dataSet.push(new HouseOwner(66, configuration.id(), ownerAccountId, 0, ""));
        }

        if (!chestCode.isEmpty()) {
            dataSet.push(new HouseChestStorage(10, configuration.id(), 0, chestCode));
        }

        container.get(HouseService.class).init(container.get(Logger.class));
        service.init(container.get(Logger.class));
    }

    @Test
    void ids() {
        assertEquals(104, new OpenChest(service).id());
        assertEquals(105, new LockChest(LockChest.LOCK, service).id());
        assertEquals(106, new LockChest(LockChest.UNLOCK, service).id());
        assertTrue(new OpenChest(service).instant());
        assertTrue(new LockChest(LockChest.LOCK, service).instant());
    }

    @Test
    void searchTrashCan() throws Exception {
        dataSet.pushHouseChest(new HouseChest(11, HouseChest.NO_HOUSE, new Position(10300, 194)));
        init(0, "");

        SearchTrashCan skill = new SearchTrashCan(service);

        assertEquals(153, skill.id());
        assertTrue(skill.instant());

        // The house chest is not a trash can
        assertFalse(skill.start(player, chest));

        assertTrue(skill.start(player, otherObject));
        assertTrue(player.interactions().is(ExchangeDialog.class));

        // Busy
        assertFalse(skill.start(player, otherObject));
    }

    @Test
    void openAsOwner() {
        init(1, "1234____");

        assertTrue(new OpenChest(service).start(player, chest));
        assertTrue(player.interactions().is(ExchangeDialog.class));
    }

    @Test
    void openNotLocked() {
        init(404, "");

        assertTrue(new OpenChest(service).start(player, chest));
        assertTrue(player.interactions().is(ExchangeDialog.class));
    }

    @Test
    void openLockedShouldAskCode() {
        init(404, "1234____");

        assertTrue(new OpenChest(service).start(player, chest));
        assertTrue(player.interactions().is(ChestCodeDialog.class));
        assertEquals(HouseCodeDialog.Mode.UNLOCK, player.interactions().get(ChestCodeDialog.class).mode());
        requestStack.assertLast("KCK0|8");
    }

    @Test
    void openForbiddenToOthers() {
        dataSet.push(new HouseOwner(66, configuration.id(), 404, 0, "", 5, GuildHouseRight.FORBID_CHESTS_OTHERS));
        init(0, "");

        assertFalse(new OpenChest(service).start(player, chest));
        assertFalse(player.interactions().interacting());
    }

    @Test
    void openLockedAsGuildMember() throws Exception {
        dataSet.use(fr.quatrevieux.araknemu.data.living.entity.guild.Guild.class).use(fr.quatrevieux.araknemu.data.living.entity.guild.GuildMember.class);
        fr.quatrevieux.araknemu.game.guild.GameGuild guild = container.get(fr.quatrevieux.araknemu.game.guild.GuildService.class)
            .create(player.player(), "My Guild", new fr.quatrevieux.araknemu.data.value.GuildEmblem(1, 2, 3, 4));

        dataSet.push(new HouseOwner(66, configuration.id(), 404, 0, "", guild.id(), GuildHouseRight.ALLOW_CHESTS_GUILD | GuildHouseRight.FORBID_CHESTS_OTHERS));
        init(0, "1234____");

        assertTrue(new OpenChest(service).start(player, chest));
        assertTrue(player.interactions().interacting());
    }

    @Test
    void openHouseWithoutOwner() {
        init(0, "");

        assertFalse(new OpenChest(service).start(player, chest));
        assertFalse(player.interactions().busy());
    }

    @Test
    void openNotAChest() {
        init(1, "");

        assertFalse(new OpenChest(service).start(player, otherObject));
    }

    @Test
    void openWhenBusy() {
        init(1, "");
        player.interactions().start(new ChestCodeDialog(player, service.get(10300, 200), service, HouseCodeDialog.Mode.CHANGE));

        assertFalse(new OpenChest(service).start(player, chest));
    }

    @Test
    void lockAsOwner() {
        init(1, "");

        assertTrue(new LockChest(LockChest.LOCK, service).start(player, chest));
        assertTrue(player.interactions().is(ChestCodeDialog.class));
        assertEquals(HouseCodeDialog.Mode.CHANGE, player.interactions().get(ChestCodeDialog.class).mode());
        requestStack.assertLast("KCK1|8");
    }

    @Test
    void lockNotOwner() {
        init(404, "");

        assertFalse(new LockChest(LockChest.UNLOCK, service).start(player, chest));
        assertFalse(new LockChest(LockChest.LOCK, service).start(player, otherObject));
        assertFalse(player.interactions().busy());
    }
}
