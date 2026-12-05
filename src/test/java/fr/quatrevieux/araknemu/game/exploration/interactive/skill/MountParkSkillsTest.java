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

import fr.quatrevieux.araknemu.data.living.entity.guild.Guild;
import fr.quatrevieux.araknemu.data.living.entity.guild.GuildMember;
import fr.quatrevieux.araknemu.data.living.entity.guild.MountParkOwner;
import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import fr.quatrevieux.araknemu.data.world.entity.environment.InteractiveObjectTemplate;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.mountpark.MountParkSaleDialog;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObject;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.exploration.mountpark.MountParkService;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GuildService;
import fr.quatrevieux.araknemu.network.game.out.info.PropertyError;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MountParkSkillsTest extends GameBaseCase {
    private ScheduledExecutorService executor;
    private MountParkService service;
    private ExplorationPlayer player;
    private GameGuild guild;
    private InteractiveObject door;
    private InteractiveObjectTemplate template;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();
        setConfigValue("guild.mountPark.minAge", "0");

        dataSet
            .pushMountParks()
            .use(MountParkOwner.class)
            .use(Guild.class)
            .use(GuildMember.class)
        ;

        executor = Executors.newSingleThreadScheduledExecutor();
        player = explorationPlayer();

        GuildService guildService = container.get(GuildService.class);
        guildService.init(container.get(Logger.class));
        guild = guildService.create(player.player(), "My Guild", new GuildEmblem(1, 20, 37, 1234));
        guild.addExperience(100_000_000_000L);

        service = container.get(MountParkService.class);
        template = new InteractiveObjectTemplate(6763, "Enclos", new int[] {177, 178, 176, 175}, 0, 0, 0);
        door = new InteractiveObject(player.map().get(200), template, executor);
        requestStack.clear();
    }

    @Override
    @AfterEach
    public void tearDown() throws fr.quatrevieux.araknemu.core.di.ContainerException {
        executor.shutdownNow();
        super.tearDown();
    }

    @Test
    void ids() {
        assertEquals(176, new ManageMountParkSale(ManageMountParkSale.BUY, service).id());
        assertEquals(177, new ManageMountParkSale(ManageMountParkSale.SELL, service).id());
        assertEquals(178, new ManageMountParkSale(ManageMountParkSale.CHANGE_PRICE, service).id());
        assertTrue(new ManageMountParkSale(ManageMountParkSale.BUY, service).instant());
    }

    @Test
    void buy() {
        service.init(container.get(Logger.class));

        assertTrue(new ManageMountParkSale(ManageMountParkSale.BUY, service).start(player, door));
        assertTrue(player.interactions().is(MountParkSaleDialog.class));
        requestStack.assertLast("RD5000|5000");
    }

    @Test
    void buyError() {
        dataSet.push(new MountParkOwner(10300, configuration.id(), guild.id(), 1, 0));
        service.init(container.get(Logger.class));

        assertFalse(new ManageMountParkSale(ManageMountParkSale.BUY, service).start(player, door));
        assertFalse(player.interactions().interacting());
        requestStack.assertLast(PropertyError.mountParkNotForSale());
    }

    @Test
    void sell() {
        dataSet.push(new MountParkOwner(10300, configuration.id(), guild.id(), 1, 0));
        service.init(container.get(Logger.class));

        assertTrue(new ManageMountParkSale(ManageMountParkSale.SELL, service).start(player, door));
        assertTrue(player.interactions().is(MountParkSaleDialog.class));
        requestStack.assertLast("RD0|5000");
    }

    @Test
    void sellError() {
        service.init(container.get(Logger.class));

        assertFalse(new ManageMountParkSale(ManageMountParkSale.CHANGE_PRICE, service).start(player, door));
        assertFalse(player.interactions().interacting());
        requestStack.assertLast(PropertyError.cantSellNotOwnedMountPark());
    }

    @Test
    void noParkOnMap() throws Exception {
        service.init(container.get(Logger.class));
        player.changeMap(container.get(ExplorationMapService.class).load(10340), 200);

        InteractiveObject other = new InteractiveObject(player.map().get(200), template, executor);

        assertFalse(new ManageMountParkSale(ManageMountParkSale.BUY, service).start(player, other));
        assertFalse(player.interactions().interacting());
    }

    @Test
    void busy() {
        service.init(container.get(Logger.class));
        player.interactions().start(new MountParkSaleDialog(player, service.get(10300), service));

        assertFalse(new ManageMountParkSale(ManageMountParkSale.BUY, service).start(player, door));
    }
}
