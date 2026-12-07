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

package fr.quatrevieux.araknemu.game.chat.channel;

import fr.quatrevieux.araknemu.core.network.session.SessionFactory;
import fr.quatrevieux.araknemu.core.network.util.DummyChannel;
import fr.quatrevieux.araknemu.data.living.entity.account.Account;
import fr.quatrevieux.araknemu.data.living.entity.account.AccountContact;
import fr.quatrevieux.araknemu.data.living.entity.account.AccountContactSettings;
import fr.quatrevieux.araknemu.data.living.entity.player.PlayerItem;
import fr.quatrevieux.araknemu.data.living.entity.player.PlayerSpell;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.account.AccountService;
import fr.quatrevieux.araknemu.game.account.GameAccount;
import fr.quatrevieux.araknemu.game.chat.ChannelType;
import fr.quatrevieux.araknemu.game.chat.event.BroadcastedMessage;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.PlayerService;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.chat.Message;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GuildService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GuildChannelTest extends GameBaseCase {
    private PlayerService service;
    private Map<GamePlayer, BroadcastedMessage> received;
    private GamePlayer gp1, gp2, gp3;

    @BeforeEach
    @Override
    public void setUp() throws Exception {
        super.setUp();

        dataSet
            .pushRaces()
            .pushSpells()
            .use(PlayerSpell.class)
            .use(PlayerItem.class)
            .use(AccountContact.class, AccountContactSettings.class)
        ;

        received = new HashMap<>();
        service = container.get(PlayerService.class);

        gp1 = load(1, "Bob");
        gp2 = load(2, "Robert");
        gp3 = load(3, "Jean");
    }

    private GamePlayer load(int id, String name) throws Exception {
        GameSession session = (GameSession) container.get(SessionFactory.class).create(new DummyChannel());
        session.attach(new GameAccount(new Account(id), container.get(AccountService.class), 2));
        GamePlayer player = service.load(session, session.account(), dataSet.pushPlayer(name, id, 2).id());
        player.dispatcher().add(BroadcastedMessage.class, e -> received.put(player, e));
        session.setPlayer(player);

        return player;
    }

    @Test
    void type() {
        assertEquals(ChannelType.GUILD, new GuildChannel(Mockito.mock(GuildService.class), service).type());
    }

    @Test
    void notInGuild() {
        GuildChannel channel = new GuildChannel(Mockito.mock(GuildService.class), service);

        assertFalse(channel.authorized(gp1));

        channel.send(gp1, new Message(ChannelType.GUILD, null, "Hello", ""));
        assertTrue(received.isEmpty());
    }

    @Test
    void sendToTheOnlineMembers() {
        GuildService guilds = Mockito.mock(GuildService.class);
        GameGuild guild = Mockito.mock(GameGuild.class);
        GameGuild other = Mockito.mock(GameGuild.class);

        Mockito.when(guilds.byPlayer(gp1)).thenReturn(guild);
        Mockito.when(guilds.byPlayer(gp2)).thenReturn(guild);
        Mockito.when(guilds.byPlayer(gp3)).thenReturn(other);

        GuildChannel channel = new GuildChannel(guilds, service);

        assertTrue(channel.authorized(gp1));

        channel.send(gp1, new Message(ChannelType.GUILD, null, "Hello", ""));

        assertEquals(2, received.size());
        assertFalse(received.containsKey(gp3));

        BroadcastedMessage event = received.get(gp2);
        assertSame(gp1, event.sender());
        assertEquals(ChannelType.GUILD, event.channel());
        assertEquals("Hello", event.message());
    }
}
