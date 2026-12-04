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

package fr.quatrevieux.araknemu.network.game.out.contact;

import fr.arakne.utils.value.constant.Race;
import fr.quatrevieux.araknemu.data.constant.ContactType;
import fr.quatrevieux.araknemu.data.living.entity.account.AccountContact;
import fr.quatrevieux.araknemu.game.account.contact.ContactEntry;
import fr.quatrevieux.araknemu.game.account.contact.ContactStatus;
import fr.quatrevieux.araknemu.game.fight.FightBaseCase;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.network.game.GameSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ContactsListTest extends FightBaseCase {
    private GameSession otherSession;
    private GamePlayer other;
    private ContactEntry otherEntry;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        otherSession = server.createSession();
        other = makeSimpleGamePlayer(10, otherSession, true);
        otherEntry = new ContactEntry(new AccountContact(1, 2, other.account().id(), ContactType.FRIEND), "ACCOUNT_10");
    }

    @Test
    void empty() {
        assertEquals("FL", new ContactsList(ContactType.FRIEND, Collections.emptyList()).toString());
        assertEquals("iL", new ContactsList(ContactType.ENEMY, Collections.emptyList()).toString());
    }

    @Test
    void offline() {
        ContactEntry entry = new ContactEntry(new AccountContact(1, 2, 999, ContactType.FRIEND), "offline");

        assertEquals("FL|offline", new ContactsList(ContactType.FRIEND, Collections.singletonList(new ContactStatus(entry, null, true))).toString());
    }

    @Test
    void onlineWithoutDetails() {
        assertEquals(
            "FL|ACCOUNT_10;?;PLAYER_10;?;-1;" + Race.CRA.ordinal() + ";0;" + (Race.CRA.ordinal() * 10),
            new ContactsList(ContactType.FRIEND, Collections.singletonList(new ContactStatus(otherEntry, other, false))).toString()
        );
    }

    @Test
    void onlineWithDetails() {
        assertEquals(
            "FL|ACCOUNT_10;1;PLAYER_10;1;-1;" + Race.CRA.ordinal() + ";0;" + (Race.CRA.ordinal() * 10),
            new ContactsList(ContactType.FRIEND, Collections.singletonList(new ContactStatus(otherEntry, other, true))).toString()
        );
    }

    @Test
    void onlineInFight() throws Exception {
        otherSession.setFighter(makePlayerFighter(other));

        assertEquals(
            "iL|ACCOUNT_10;2;PLAYER_10;1;-1;" + Race.CRA.ordinal() + ";0;" + (Race.CRA.ordinal() * 10),
            new ContactsList(ContactType.ENEMY, Collections.singletonList(new ContactStatus(otherEntry, other, true))).toString()
        );
    }

    @Test
    void multiple() {
        ContactEntry offline = new ContactEntry(new AccountContact(1, 2, 999, ContactType.FRIEND), "offline");

        assertEquals(
            "FL|offline|ACCOUNT_10;?;PLAYER_10;?;-1;" + Race.CRA.ordinal() + ";0;" + (Race.CRA.ordinal() * 10),
            new ContactsList(ContactType.FRIEND, Arrays.asList(
                new ContactStatus(offline, null, false),
                new ContactStatus(otherEntry, other, false)
            )).toString()
        );
    }
}
