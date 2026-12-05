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

package fr.quatrevieux.araknemu.game.handler.mountpark;

import fr.quatrevieux.araknemu.data.living.entity.account.Account;
import fr.quatrevieux.araknemu.data.living.entity.account.AccountBank;
import fr.quatrevieux.araknemu.data.living.entity.account.BankItem;
import fr.quatrevieux.araknemu.data.living.entity.guild.Guild;
import fr.quatrevieux.araknemu.data.living.entity.guild.GuildMember;
import fr.quatrevieux.araknemu.data.living.entity.guild.MountParkOwner;
import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.mountpark.MountParkSaleDialog;
import fr.quatrevieux.araknemu.game.exploration.mountpark.MountParkService;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GuildService;
import fr.quatrevieux.araknemu.network.game.in.mountpark.BuyMountPark;
import fr.quatrevieux.araknemu.network.game.in.mountpark.LeaveMountParkSale;
import fr.quatrevieux.araknemu.network.game.in.mountpark.SellMountPark;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MountParkHandlersTest extends GameBaseCase {
    private MountParkService service;
    private ExplorationPlayer player;
    private GameGuild guild;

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
            .use(Account.class)
            .use(AccountBank.class)
            .use(BankItem.class)
        ;

        player = explorationPlayer();

        GuildService guildService = container.get(GuildService.class);
        guildService.init(container.get(Logger.class));
        guild = guildService.create(player.player(), "My Guild", new GuildEmblem(1, 20, 37, 1234));
        guild.addExperience(100_000_000_000L);

        service = container.get(MountParkService.class);
    }

    @Test
    void buyMountPark() throws Exception {
        service.init(container.get(Logger.class));
        player.interactions().start(new MountParkSaleDialog(player, service.get(10300), service));

        handlePacket(new BuyMountPark(5000));

        assertTrue(service.get(10300).ownedBy(guild.id()));
        assertFalse(player.interactions().interacting());
    }

    @Test
    void sellMountPark() throws Exception {
        dataSet.push(new MountParkOwner(10300, configuration.id(), guild.id(), 1, 0));
        service.init(container.get(Logger.class));
        player.interactions().start(new MountParkSaleDialog(player, service.get(10300), service));

        handlePacket(new SellMountPark(9000));

        assertEquals(9000, service.get(10300).price());
        assertFalse(player.interactions().interacting());
    }

    @Test
    void closeMountParkSale() throws Exception {
        service.init(container.get(Logger.class));
        player.interactions().start(new MountParkSaleDialog(player, service.get(10300), service));
        requestStack.clear();

        handlePacket(new LeaveMountParkSale());

        requestStack.assertLast("Rv");
        assertFalse(player.interactions().interacting());
    }

    @Test
    void closeMountParkSaleAlreadyClosed() throws Exception {
        requestStack.clear();

        handlePacket(new LeaveMountParkSale());

        requestStack.assertEmpty();
    }
}
