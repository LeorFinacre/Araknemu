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

/**
 * Shared equality and hash code for {@link Characteristics} implementations
 *
 * All implementations must use these methods so that two maps holding the same values are equal,
 * and have the same hash code, whatever their class
 */
public final class CharacteristicsUtils {
    private static final Characteristic[] CHARACTERISTICS = Characteristic.values();

    private CharacteristicsUtils() {
        // Utility class
    }

    /**
     * Check equality of two characteristics maps
     * Two maps are equal if and only if all characteristic values are equal
     */
    public static boolean equals(Characteristics first, Characteristics second) {
        if (first == second) {
            return true;
        }

        for (Characteristic characteristic : CHARACTERISTICS) {
            if (first.get(characteristic) != second.get(characteristic)) {
                return false;
            }
        }

        return true;
    }

    /**
     * Compute the hash code of a characteristics map
     * Only non-zero values are taken into account
     */
    public static int hashCode(Characteristics characteristics) {
        int h = 0;

        for (Characteristic characteristic : CHARACTERISTICS) {
            final int value = characteristics.get(characteristic);

            if (value != 0) {
                h += characteristic.hashCode() ^ value;
            }
        }

        return h;
    }
}
