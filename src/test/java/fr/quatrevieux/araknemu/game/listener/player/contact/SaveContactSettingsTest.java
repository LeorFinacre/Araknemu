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

import fr.quatrevieux.araknemu.data.living.entity.account.AccountContactSettings;
import fr.quatrevieux.araknemu.data.living.repository.account.AccountContactSettingsRepository;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.account.contact.event.NotifyOnConnectChanged;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SaveContactSettingsTest extends GameBaseCase {
    private SaveContactSettings listener;
    private AccountContactSettingsRepository repository;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.use(AccountContactSettings.class);

        repository = container.get(AccountContactSettingsRepository.class);
        listener = new SaveContactSettings(repository);
    }

    @Test
    void onNotifyOnConnectChanged() {
        listener.on(new NotifyOnConnectChanged(new AccountContactSettings(1, 2, false)));
        assertFalse(repository.get(new AccountContactSettings(1, 2)).notifyOnConnect());

        listener.on(new NotifyOnConnectChanged(new AccountContactSettings(1, 2, true)));
        assertTrue(repository.get(new AccountContactSettings(1, 2)).notifyOnConnect());
    }

    @Test
    void event() {
        assertEquals(NotifyOnConnectChanged.class, listener.event());
    }
}
