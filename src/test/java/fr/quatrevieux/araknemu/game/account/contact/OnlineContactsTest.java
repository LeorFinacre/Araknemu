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

package fr.quatrevieux.araknemu.game.account.contact;

import fr.quatrevieux.araknemu.data.constant.ContactType;
import fr.quatrevieux.araknemu.data.living.entity.account.AccountContact;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.PlayerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OnlineContactsTest extends GameBaseCase {
    private OnlineContacts onlineContacts;
    private GamePlayer player;
    private GamePlayer other;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        onlineContacts = new OnlineContacts(container.get(PlayerService.class));
        player = gamePlayer(true);
        other = makeSimpleGamePlayer(10, server.createSession(), true);
    }

    @Test
    void byName() {
        assertSame(other, onlineContacts.byName("PLAYER_10").get());
        assertSame(other, onlineContacts.byName("player_10").get());
        assertFalse(onlineContacts.byName("not_found").isPresent());
    }

    @Test
    void byPseudo() {
        assertSame(other, onlineContacts.byPseudo("ACCOUNT_10").get());
        assertSame(other, onlineContacts.byPseudo("account_10").get());
        assertSame(player, onlineContacts.byPseudo("bob").get());
        assertFalse(onlineContacts.byPseudo("PLAYER_10").isPresent());
    }

    @Test
    void statusOffline() {
        ContactEntry entry = new ContactEntry(new AccountContact(1, 2, 999, ContactType.FRIEND), "offline");
        ContactStatus status = onlineContacts.status(player, entry);

        assertSame(entry, status.entry());
        assertFalse(status.online());
        assertFalse(status.player().isPresent());
        assertFalse(status.detailed());
    }

    @Test
    void statusOnlineNotMutual() throws ContactException {
        ContactEntry entry = player.contacts().add(ContactType.FRIEND, other.account().id(), "ACCOUNT_10");
        ContactStatus status = onlineContacts.status(player, entry);

        assertTrue(status.online());
        assertSame(other, status.player().get());
        assertFalse(status.detailed());
    }

    @Test
    void statusOnlineAndMutualFriend() throws ContactException {
        ContactEntry entry = player.contacts().add(ContactType.FRIEND, other.account().id(), "ACCOUNT_10");
        other.contacts().add(ContactType.FRIEND, player.account().id(), "bob");

        ContactStatus status = onlineContacts.status(player, entry);

        assertTrue(status.online());
        assertTrue(status.detailed());
    }

    @Test
    void statusWhenOwnerIsEnemyOfTheContact() throws ContactException {
        ContactEntry entry = player.contacts().add(ContactType.FRIEND, other.account().id(), "ACCOUNT_10");
        other.contacts().add(ContactType.ENEMY, player.account().id(), "bob");

        assertFalse(onlineContacts.status(player, entry).detailed());
    }

    @Test
    void list() throws ContactException {
        player.contacts().add(ContactType.FRIEND, other.account().id(), "ACCOUNT_10");
        player.contacts().add(ContactType.FRIEND, 999, "offline");
        player.contacts().add(ContactType.ENEMY, 998, "enemy");

        List<ContactStatus> friends = onlineContacts.list(player, ContactType.FRIEND);

        assertEquals(2, friends.size());
        assertEquals("ACCOUNT_10", friends.get(0).entry().pseudo());
        assertTrue(friends.get(0).online());
        assertEquals("offline", friends.get(1).entry().pseudo());
        assertFalse(friends.get(1).online());

        List<ContactStatus> enemies = onlineContacts.list(player, ContactType.ENEMY);

        assertEquals(1, enemies.size());
        assertEquals("enemy", enemies.get(0).entry().pseudo());
    }
}
