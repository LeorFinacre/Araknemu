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

import fr.quatrevieux.araknemu.data.transformer.Transformer;
import fr.quatrevieux.araknemu.data.transformer.TransformerException;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.PolyNull;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Transform guild tax collector spells levels to database string
 *
 * Format: [spellId]:[level](,[spellId]:[level])*
 */
public final class GuildSpellsTransformer implements Transformer<Map<Integer, Integer>> {
    @Override
    public @NonNull String serialize(@PolyNull Map<Integer, Integer> value) {
        if (value == null || value.isEmpty()) {
            return "";
        }

        final StringBuilder sb = new StringBuilder();

        for (Map.Entry<Integer, Integer> entry : value.entrySet()) {
            if (sb.length() > 0) {
                sb.append(',');
            }

            sb.append(entry.getKey()).append(':').append(entry.getValue());
        }

        return sb.toString();
    }

    @Override
    public @NonNull Map<Integer, Integer> unserialize(@PolyNull String serialize) throws TransformerException {
        final Map<Integer, Integer> spells = new LinkedHashMap<>();

        if (serialize == null || serialize.isEmpty()) {
            return spells;
        }

        try {
            for (String entry : serialize.split(",")) {
                final String[] parts = entry.split(":", 2);

                if (parts.length != 2) {
                    throw new TransformerException("Invalid guild spell " + entry);
                }

                spells.put(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
            }
        } catch (NumberFormatException e) {
            throw new TransformerException("Invalid guild spells " + serialize, e);
        }

        return spells;
    }
}
