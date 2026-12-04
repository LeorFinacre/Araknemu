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
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.account.contact.ContactEntry;
import fr.quatrevieux.araknemu.game.account.contact.ContactStatus;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AddContactSuccessTest extends GameBaseCase {
    @Test
    void friend() throws Exception {
        GamePlayer other = makeSimpleGamePlayer(10, server.createSession(), true);
        ContactEntry entry = new ContactEntry(new AccountContact(1, 2, other.account().id(), ContactType.FRIEND), "ACCOUNT_10");

        assertEquals(
            "FAKACCOUNT_10;1;PLAYER_10;1;-1;" + Race.CRA.ordinal() + ";0;" + (Race.CRA.ordinal() * 10),
            new AddContactSuccess(new ContactStatus(entry, other, true)).toString()
        );
    }

    @Test
    void enemy() throws Exception {
        GamePlayer other = makeSimpleGamePlayer(10, server.createSession(), true);
        ContactEntry entry = new ContactEntry(new AccountContact(1, 2, other.account().id(), ContactType.ENEMY), "ACCOUNT_10");

        assertEquals(
            "iAKACCOUNT_10;?;PLAYER_10;?;-1;" + Race.CRA.ordinal() + ";0;" + (Race.CRA.ordinal() * 10),
            new AddContactSuccess(new ContactStatus(entry, other, false)).toString()
        );
    }
}
