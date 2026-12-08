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
import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.nullness.qual.PolyNull;

/**
 * Transform guild emblem to database string
 *
 * Format: [backgroundId],[backgroundColor],[symbolId],[symbolColor] using decimal numbers
 */
public final class GuildEmblemTransformer implements Transformer<GuildEmblem> {
    @Override
    public @PolyNull String serialize(@PolyNull GuildEmblem value) {
        if (value == null) {
            return null;
        }

        return value.backgroundId() + "," + value.backgroundColor() + "," + value.symbolId() + "," + value.symbolColor();
    }

    @Override
    public @PolyNull GuildEmblem unserialize(@PolyNull String serialize) throws TransformerException {
        if (serialize == null) {
            return null;
        }

        final String[] parts = serialize.split(",");

        if (parts.length != 4) {
            throw new TransformerException("Invalid guild emblem " + serialize);
        }

        try {
            return new GuildEmblem(
                parsePart(parts[0]),
                parsePart(parts[1]),
                parsePart(parts[2]),
                parsePart(parts[3])
            );
        } catch (NumberFormatException e) {
            throw new TransformerException("Invalid guild emblem " + serialize, e);
        }
    }

    private @NonNegative int parsePart(String part) {
        final int value = Integer.parseInt(part);

        if (value < 0) {
            throw new NumberFormatException("Emblem values must be positive");
        }

        return value;
    }
}
