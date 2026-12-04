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

package fr.quatrevieux.araknemu.game.handler.contact;

import fr.quatrevieux.araknemu.data.constant.ContactType;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.account.contact.OnlineContacts;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.network.game.in.contact.ContactTarget;
import fr.quatrevieux.araknemu.network.game.in.contact.RemoveContactRequest;
import fr.quatrevieux.araknemu.network.game.out.contact.RemoveContactError;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RemoveContactTest extends GameBaseCase {
    private RemoveContact handler;
    private GamePlayer player;
    private GamePlayer other;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        handler = new RemoveContact(container.get(OnlineContacts.class));
        player = gamePlayer(true);
        other = makeSimpleGamePlayer(10, server.createSession(), true);
        requestStack.clear();
    }

    @Test
    void removeByAccountPseudo() throws Exception {
        player.contacts().add(ContactType.FRIEND, 999, "offline");

        handler.handle(session, new RemoveContactRequest(ContactType.FRIEND, new ContactTarget("OFFLINE", true)));

        assertFalse(player.contacts().get(999).isPresent());
        requestStack.assertLast("FDK");
    }

    @Test
    void removeByCharacterName() throws Exception {
        player.contacts().add(ContactType.ENEMY, other.account().id(), "ACCOUNT_10");

        handler.handle(session, new RemoveContactRequest(ContactType.ENEMY, new ContactTarget("player_10", false)));

        assertFalse(player.contacts().get(other.account().id()).isPresent());
        requestStack.assertLast("iDK");
    }

    @Test
    void removeByCharacterNameNotOnline() throws Exception {
        player.contacts().add(ContactType.FRIEND, 999, "offline");

        assertErrorPacket(
            new RemoveContactError(ContactType.FRIEND),
            () -> handler.handle(session, new RemoveContactRequest(ContactType.FRIEND, new ContactTarget("offline", false)))
        );

        assertTrue(player.contacts().get(999).isPresent());
    }

    @Test
    void removeNotOnTheList() throws Exception {
        assertErrorPacket(
            new RemoveContactError(ContactType.FRIEND),
            () -> handler.handle(session, new RemoveContactRequest(ContactType.FRIEND, new ContactTarget("ACCOUNT_10", true)))
        );

        assertErrorPacket(
            new RemoveContactError(ContactType.FRIEND),
            () -> handler.handle(session, new RemoveContactRequest(ContactType.FRIEND, new ContactTarget("PLAYER_10", false)))
        );
    }

    @Test
    void removeWithWrongType() throws Exception {
        player.contacts().add(ContactType.ENEMY, other.account().id(), "ACCOUNT_10");

        assertErrorPacket(
            new RemoveContactError(ContactType.FRIEND),
            () -> handler.handle(session, new RemoveContactRequest(ContactType.FRIEND, new ContactTarget("ACCOUNT_10", true)))
        );

        assertTrue(player.contacts().has(ContactType.ENEMY, other.account().id()));
    }

    @Test
    void functional() throws Exception {
        player.contacts().add(ContactType.FRIEND, 999, "offline");

        handlePacket(new RemoveContactRequest(ContactType.FRIEND, new ContactTarget("offline", true)));

        assertFalse(player.contacts().get(999).isPresent());
        requestStack.assertLast("FDK");
    }
}
