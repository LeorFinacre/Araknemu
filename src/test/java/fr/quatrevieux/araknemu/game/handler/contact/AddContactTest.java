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

import fr.arakne.utils.value.constant.Race;
import fr.quatrevieux.araknemu.data.constant.ContactType;
import fr.quatrevieux.araknemu.data.living.repository.account.AccountContactRepository;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.account.contact.ContactException;
import fr.quatrevieux.araknemu.game.account.contact.OnlineContacts;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.network.game.in.contact.AddContactRequest;
import fr.quatrevieux.araknemu.network.game.in.contact.ContactTarget;
import fr.quatrevieux.araknemu.network.game.out.contact.AddContactError;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AddContactTest extends GameBaseCase {
    private AddContact handler;
    private GamePlayer player;
    private GamePlayer other;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        handler = new AddContact(container.get(OnlineContacts.class));
        player = gamePlayer(true);
        other = makeSimpleGamePlayer(10, server.createSession(), true);
        requestStack.clear();
    }

    @Test
    void addFriendByCharacterName() throws Exception {
        handler.handle(session, new AddContactRequest(ContactType.FRIEND, new ContactTarget("player_10", false)));

        assertTrue(player.contacts().has(ContactType.FRIEND, other.account().id()));
        assertEquals("ACCOUNT_10", player.contacts().get(other.account().id()).get().pseudo());
        requestStack.assertLast("FAKACCOUNT_10;?;PLAYER_10;?;-1;" + Race.CRA.ordinal() + ";0;" + (Race.CRA.ordinal() * 10));
    }

    @Test
    void addFriendByAccountPseudoShouldDisplayDetailsIfMutual() throws Exception {
        other.contacts().add(ContactType.FRIEND, player.account().id(), "bob");

        handler.handle(session, new AddContactRequest(ContactType.FRIEND, new ContactTarget("account_10", true)));

        assertTrue(player.contacts().has(ContactType.FRIEND, other.account().id()));
        requestStack.assertLast("FAKACCOUNT_10;1;PLAYER_10;1;-1;" + Race.CRA.ordinal() + ";0;" + (Race.CRA.ordinal() * 10));
    }

    @Test
    void addEnemy() throws Exception {
        handler.handle(session, new AddContactRequest(ContactType.ENEMY, new ContactTarget("PLAYER_10", false)));

        assertTrue(player.contacts().has(ContactType.ENEMY, other.account().id()));
        assertFalse(player.contacts().has(ContactType.FRIEND, other.account().id()));
        requestStack.assertLast("iAKACCOUNT_10;?;PLAYER_10;?;-1;" + Race.CRA.ordinal() + ";0;" + (Race.CRA.ordinal() * 10));
    }

    @Test
    void addShouldBePersisted() throws Exception {
        handler.handle(session, new AddContactRequest(ContactType.FRIEND, new ContactTarget("PLAYER_10", false)));

        assertTrue(
            container.get(AccountContactRepository.class).byAccount(player.account().id(), player.account().serverId()).stream()
                .anyMatch(contact -> contact.contactAccountId() == other.account().id() && contact.type() == ContactType.FRIEND)
        );
    }

    @Test
    void notFound() {
        assertErrorPacket(
            new AddContactError(ContactType.FRIEND, ContactException.Reason.NOT_FOUND),
            () -> handler.handle(session, new AddContactRequest(ContactType.FRIEND, new ContactTarget("not_found", false)))
        );

        assertErrorPacket(
            new AddContactError(ContactType.ENEMY, ContactException.Reason.NOT_FOUND),
            () -> handler.handle(session, new AddContactRequest(ContactType.ENEMY, new ContactTarget("PLAYER_10", true)))
        );

        assertEquals(0, player.contacts().count(ContactType.FRIEND));
        assertEquals(0, player.contacts().count(ContactType.ENEMY));
    }

    @Test
    void self() {
        assertErrorPacket(
            new AddContactError(ContactType.FRIEND, ContactException.Reason.SELF),
            () -> handler.handle(session, new AddContactRequest(ContactType.FRIEND, new ContactTarget("Bob", false)))
        );
    }

    @Test
    void alreadyAdded() throws Exception {
        handler.handle(session, new AddContactRequest(ContactType.FRIEND, new ContactTarget("PLAYER_10", false)));

        assertErrorPacket(
            new AddContactError(ContactType.ENEMY, ContactException.Reason.ALREADY_ADDED),
            () -> handler.handle(session, new AddContactRequest(ContactType.ENEMY, new ContactTarget("PLAYER_10", false)))
        );
    }

    @Test
    void listFull() throws Exception {
        for (int i = 0; i < 50; ++i) {
            player.contacts().add(ContactType.FRIEND, 1000 + i, "contact_" + i);
        }

        assertErrorPacket(
            new AddContactError(ContactType.FRIEND, ContactException.Reason.LIST_FULL),
            () -> handler.handle(session, new AddContactRequest(ContactType.FRIEND, new ContactTarget("PLAYER_10", false)))
        );
    }

    @Test
    void functional() throws Exception {
        handlePacket(new AddContactRequest(ContactType.FRIEND, new ContactTarget("PLAYER_10", false)));

        assertTrue(player.contacts().has(ContactType.FRIEND, other.account().id()));
        requestStack.assertLast("FAKACCOUNT_10;?;PLAYER_10;?;-1;" + Race.CRA.ordinal() + ";0;" + (Race.CRA.ordinal() * 10));
    }
}
