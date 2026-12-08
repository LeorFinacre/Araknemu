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

package fr.quatrevieux.araknemu.data.living.transformer;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import fr.quatrevieux.araknemu.data.living.entity.account.AccountSettings;
import fr.quatrevieux.araknemu.data.transformer.Transformer;
import fr.quatrevieux.araknemu.data.transformer.TransformerException;
import org.checkerframework.checker.nullness.qual.PolyNull;

import java.lang.reflect.Type;
import java.util.Map;

/**
 * Transform the account settings to JSON
 * A null or empty value gives empty settings
 */
public final class AccountSettingsTransformer implements Transformer<AccountSettings> {
    private final Gson gson;
    private final Type jsonType = new TypeToken<Map<String, Object>>() { }.getType();

    public AccountSettingsTransformer(Gson gson) {
        this.gson = gson;
    }

    public AccountSettingsTransformer() {
        this(new Gson());
    }

    @Override
    public @PolyNull String serialize(@PolyNull AccountSettings value) {
        if (value == null) {
            return null;
        }

        return gson.toJson(value.values(), jsonType);
    }

    @Override
    public @PolyNull AccountSettings unserialize(@PolyNull String serialize) throws TransformerException {
        if (serialize == null || serialize.isEmpty()) {
            return new AccountSettings();
        }

        final Map<String, Object> values;

        try {
            values = gson.fromJson(serialize, jsonType);
        } catch (JsonParseException e) {
            throw new TransformerException("Invalid JSON : " + serialize, e);
        }

        return values == null ? new AccountSettings() : new AccountSettings(values);
    }
}
