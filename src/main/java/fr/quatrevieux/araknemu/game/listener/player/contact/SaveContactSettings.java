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

import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.game.account.GameAccount;
import fr.quatrevieux.araknemu.game.account.contact.ContactService;
import fr.quatrevieux.araknemu.game.account.contact.event.NotifyOnConnectChanged;

/**
 * Save the contact list settings into the database
 */
public final class SaveContactSettings implements Listener<NotifyOnConnectChanged> {
    private final GameAccount account;

    public SaveContactSettings(GameAccount account) {
        this.account = account;
    }

    @Override
    public void on(NotifyOnConnectChanged event) {
        account.settings().set(ContactService.NOTIFY_ON_CONNECT_SETTING, event.enabled());
        account.saveSettings();
    }

    @Override
    public Class<NotifyOnConnectChanged> event() {
        return NotifyOnConnectChanged.class;
    }
}
