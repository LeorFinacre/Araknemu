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

package fr.quatrevieux.araknemu.data.living.entity.account;

import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AccountSettingsTest {
    @Test
    void getBoolean() {
        AccountSettings settings = new AccountSettings(Collections.singletonMap("foo", false));

        assertFalse(settings.getBoolean("foo", true));
        assertTrue(settings.getBoolean("bar", true));
        assertFalse(settings.getBoolean("bar", false));
    }

    @Test
    void getBooleanWithInvalidTypeShouldReturnDefault() {
        AccountSettings settings = new AccountSettings(Collections.singletonMap("foo", "bar"));

        assertTrue(settings.getBoolean("foo", true));
    }

    @Test
    void set() {
        AccountSettings settings = new AccountSettings();

        settings.set("foo", false);
        assertFalse(settings.getBoolean("foo", true));
        assertEquals(Collections.singletonMap("foo", false), settings.values());
    }

    @Test
    void valuesShouldBeImmutable() {
        assertThrows(UnsupportedOperationException.class, () -> new AccountSettings().values().put("foo", true));
    }
}
