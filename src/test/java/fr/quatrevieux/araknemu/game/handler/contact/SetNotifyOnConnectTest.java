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

import fr.quatrevieux.araknemu.core.network.exception.CloseImmediately;
import fr.quatrevieux.araknemu.data.living.entity.account.Account;
import fr.quatrevieux.araknemu.data.living.repository.account.AccountRepository;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.account.contact.ContactService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.network.game.in.contact.SetNotifyOnConnectRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SetNotifyOnConnectTest extends GameBaseCase {
    private SetNotifyOnConnect handler;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.use(Account.class);
        dataSet.push(new Account(-1, "toto", "", "bob")); // Session account

        handler = new SetNotifyOnConnect();
    }

    @Test
    void notPlaying() {
        assertThrows(CloseImmediately.class, () -> handler.handle(session, new SetNotifyOnConnectRequest(false)));
    }

    @Test
    void handle() throws Exception {
        GamePlayer player = gamePlayer();

        handler.handle(session, new SetNotifyOnConnectRequest(false));
        assertFalse(player.contacts().notifyOnConnect());
        requestStack.assertLast("FO-");

        handler.handle(session, new SetNotifyOnConnectRequest(true));
        assertTrue(player.contacts().notifyOnConnect());
        requestStack.assertLast("FO+");
    }

    @Test
    void functionalShouldBePersisted() throws Exception {
        GamePlayer player = gamePlayer(true);

        handlePacket(new SetNotifyOnConnectRequest(false));

        requestStack.assertLast("FO-");
        assertFalse(
            container.get(AccountRepository.class)
                .get(new Account(player.account().id()))
                .settings()
                .getBoolean(ContactService.NOTIFY_ON_CONNECT_SETTING, true)
        );
    }
}
