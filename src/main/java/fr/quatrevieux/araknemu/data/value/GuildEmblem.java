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

package fr.quatrevieux.araknemu.data.value;

import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Emblem of a guild
 * Composed of a background and a symbol, each one with a shape and a color
 */
public final class GuildEmblem {
    private final @NonNegative int backgroundId;
    private final @NonNegative int backgroundColor;
    private final @NonNegative int symbolId;
    private final @NonNegative int symbolColor;

    /**
     * @param backgroundId The background shape id
     * @param backgroundColor The background color, as RGB int
     * @param symbolId The symbol id
     * @param symbolColor The symbol color, as RGB int
     */
    public GuildEmblem(@NonNegative int backgroundId, @NonNegative int backgroundColor, @NonNegative int symbolId, @NonNegative int symbolColor) {
        this.backgroundId = backgroundId;
        this.backgroundColor = backgroundColor;
        this.symbolId = symbolId;
        this.symbolColor = symbolColor;
    }

    /**
     * The background shape id
     */
    public @NonNegative int backgroundId() {
        return backgroundId;
    }

    /**
     * The background color, as RGB int
     */
    public @NonNegative int backgroundColor() {
        return backgroundColor;
    }

    /**
     * The symbol id
     */
    public @NonNegative int symbolId() {
        return symbolId;
    }

    /**
     * The symbol color, as RGB int
     */
    public @NonNegative int symbolColor() {
        return symbolColor;
    }

    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof GuildEmblem)) {
            return false;
        }

        final GuildEmblem other = (GuildEmblem) o;

        return backgroundId == other.backgroundId
            && backgroundColor == other.backgroundColor
            && symbolId == other.symbolId
            && symbolColor == other.symbolColor
        ;
    }

    @Override
    public int hashCode() {
        int result = backgroundId;

        result = 31 * result + backgroundColor;
        result = 31 * result + symbolId;
        result = 31 * result + symbolColor;

        return result;
    }

    @Override
    public String toString() {
        return "GuildEmblem(" + backgroundId + ", " + backgroundColor + ", " + symbolId + ", " + symbolColor + ")";
    }
}
