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

package fr.quatrevieux.araknemu.game.listener.player.contact;

import fr.quatrevieux.araknemu.core.network.util.DummyChannel;
import fr.quatrevieux.araknemu.data.constant.ContactType;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.account.contact.OnlineContacts;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.event.GameJoined;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NotifyFriendsOnConnectTest extends GameBaseCase {
    private GamePlayer player;
    private GameSession friendSession;
    private GamePlayer friend;
    private SendingRequestStack friendStack;
    private NotifyFriendsOnConnect listener;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        player = gamePlayer(true);
        friendSession = server.createSession();
        friend = makeSimpleGamePlayer(10, friendSession, true);
        friendStack = new SendingRequestStack((DummyChannel) friendSession.channel());
        friendStack.clear();

        listener = new NotifyFriendsOnConnect(player, container.get(OnlineContacts.class));
    }

    @Test
    void shouldNotifyPlayersWhoHaveThePlayerAsFriend() throws Exception {
        friend.contacts().add(ContactType.FRIEND, player.account().id(), "bob");

        listener.on(new GameJoined());

        friendStack.assertLast(Information.friendConnected("bob", "Bob"));
        requestStack.assertNotContainsPrefix("Im0143");
    }

    @Test
    void shouldNotNotifyWhenNotificationIsDisabled() throws Exception {
        friend.contacts().add(ContactType.FRIEND, player.account().id(), "bob");
        friend.contacts().setNotifyOnConnect(false);

        listener.on(new GameJoined());

        friendStack.assertNotContainsPrefix("Im0143");
    }

    @Test
    void shouldNotNotifyEnemies() throws Exception {
        friend.contacts().add(ContactType.ENEMY, player.account().id(), "bob");

        listener.on(new GameJoined());

        friendStack.assertNotContainsPrefix("Im0143");
    }

    @Test
    void shouldNotNotifyPlayersWhoAreOnlyInThePlayerFriendList() throws Exception {
        player.contacts().add(ContactType.FRIEND, friend.account().id(), "ACCOUNT_10");

        listener.on(new GameJoined());

        friendStack.assertNotContainsPrefix("Im0143");
    }

    @Test
    void functionalListenerRegisteredOnPlayerLoaded() throws Exception {
        friend.contacts().add(ContactType.FRIEND, player.account().id(), "bob");

        player.dispatch(new GameJoined());

        friendStack.assertLast(Information.friendConnected("bob", "Bob"));
    }

    @Test
    void event() {
        assertEquals(GameJoined.class, listener.event());
    }
}
