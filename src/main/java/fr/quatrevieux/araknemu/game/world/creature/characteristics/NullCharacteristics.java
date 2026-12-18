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

package fr.quatrevieux.araknemu.game.world.creature.characteristics;

import fr.quatrevieux.araknemu.data.constant.Characteristic;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Empty characteristics: all values are zero
 *
 * Use {@link NullCharacteristics#INSTANCE} instead of a new empty map when no characteristics are needed
 */
public final class NullCharacteristics implements Characteristics {
    public static final NullCharacteristics INSTANCE = new NullCharacteristics();

    private NullCharacteristics() {
        // Singleton
    }

    @Override
    public int get(Characteristic characteristic) {
        return 0;
    }

    @Override
    public boolean equals(@Nullable Object obj) {
        return obj instanceof Characteristics && CharacteristicsUtils.equals(this, (Characteristics) obj);
    }

    @Override
    public int hashCode() {
        return 0;
    }

    @Override
    public String toString() {
        return "NullCharacteristics";
    }
}
