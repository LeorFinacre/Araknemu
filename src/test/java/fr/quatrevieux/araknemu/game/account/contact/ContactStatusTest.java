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
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ContactStatusTest extends GameBaseCase {
    @Test
    void offlineIsNeverDetailed() {
        ContactEntry entry = new ContactEntry(new AccountContact(1, 2, 3, ContactType.FRIEND), "pseudo");
        ContactStatus status = new ContactStatus(entry, null, true);

        assertSame(entry, status.entry());
        assertFalse(status.online());
        assertFalse(status.player().isPresent());
        assertFalse(status.detailed());
    }

    @Test
    void online() throws Exception {
        GamePlayer player = gamePlayer();
        ContactEntry entry = new ContactEntry(new AccountContact(5, 2, 1, ContactType.FRIEND), "bob");

        assertTrue(new ContactStatus(entry, player, true).online());
        assertTrue(new ContactStatus(entry, player, true).detailed());
        assertSame(player, new ContactStatus(entry, player, true).player().get());
        assertFalse(new ContactStatus(entry, player, false).detailed());
    }
}
