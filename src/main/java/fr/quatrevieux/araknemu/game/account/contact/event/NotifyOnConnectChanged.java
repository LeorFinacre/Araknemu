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

package fr.quatrevieux.araknemu.game.account.contact.event;

import fr.quatrevieux.araknemu.data.living.entity.account.AccountContactSettings;

/**
 * Event triggered when the friend connection notification is enabled or disabled
 */
public final class NotifyOnConnectChanged {
    private final AccountContactSettings settings;

    public NotifyOnConnectChanged(AccountContactSettings settings) {
        this.settings = settings;
    }

    /**
     * The new contact list settings
     */
    public AccountContactSettings settings() {
        return settings;
    }

    /**
     * Is the notification enabled ?
     */
    public boolean enabled() {
        return settings.notifyOnConnect();
    }
}
