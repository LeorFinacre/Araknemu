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

import fr.quatrevieux.araknemu.data.living.entity.account.Account;
import fr.quatrevieux.araknemu.data.living.repository.account.AccountRepository;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.account.contact.ContactService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.account.contact.event.NotifyOnConnectChanged;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SaveContactSettingsTest extends GameBaseCase {
    private SaveContactSettings listener;
    private GamePlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.use(Account.class);
        dataSet.push(new Account(-1, "toto", "", "bob")); // Session account

        player = gamePlayer(true);
        listener = new SaveContactSettings(player.account());
    }

    @Test
    void onNotifyOnConnectChanged() {
        AccountRepository repository = container.get(AccountRepository.class);

        listener.on(new NotifyOnConnectChanged(false));
        assertFalse(player.account().settings().getBoolean(ContactService.NOTIFY_ON_CONNECT_SETTING, true));
        assertFalse(repository.get(new Account(player.account().id())).settings().getBoolean(ContactService.NOTIFY_ON_CONNECT_SETTING, true));

        listener.on(new NotifyOnConnectChanged(true));
        assertTrue(repository.get(new Account(player.account().id())).settings().getBoolean(ContactService.NOTIFY_ON_CONNECT_SETTING, false));
    }

    @Test
    void event() {
        assertEquals(NotifyOnConnectChanged.class, listener.event());
    }
}
