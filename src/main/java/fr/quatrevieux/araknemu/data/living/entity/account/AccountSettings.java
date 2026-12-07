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

import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Arbitrary settings of an account, shared by all the game servers
 * The settings are stored as JSON into the account
 */
public final class AccountSettings {
    private final Map<String, Object> values;

    public AccountSettings(Map<String, Object> values) {
        this.values = new HashMap<>(values);
    }

    public AccountSettings() {
        this(Collections.emptyMap());
    }

    /**
     * Get a boolean setting
     *
     * @param key The setting name
     * @param defaultValue The value to use if the setting is not defined, or is not a boolean
     */
    public boolean getBoolean(String key, boolean defaultValue) {
        final @Nullable Object value = values.get(key);

        return value instanceof Boolean bool ? bool : defaultValue;
    }

    /**
     * Define a setting value
     *
     * @param key The setting name
     * @param value The new value
     */
    public void set(String key, Object value) {
        values.put(key, value);
    }

    /**
     * Get all the settings values
     */
    public Map<String, Object> values() {
        return Collections.unmodifiableMap(values);
    }
}
