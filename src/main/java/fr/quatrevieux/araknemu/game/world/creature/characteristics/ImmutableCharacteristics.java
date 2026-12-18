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
 * Immutable characteristics map
 *
 * Use it for characteristics which are never modified, like the data loaded from the database
 * (monster grades, race base stats...). The instance can be safely shared.
 */
public final class ImmutableCharacteristics implements Characteristics {
    private static final Characteristic[] CHARACTERISTICS = Characteristic.values();

    private final int[] values;

    private ImmutableCharacteristics(int[] values) {
        this.values = values;
    }

    @Override
    @SuppressWarnings("array.access.unsafe.high") // The array has one cell per characteristic
    public int get(Characteristic characteristic) {
        return values[characteristic.ordinal()];
    }

    @Override
    public boolean equals(@Nullable Object obj) {
        return obj instanceof Characteristics && CharacteristicsUtils.equals(this, (Characteristics) obj);
    }

    @Override
    public int hashCode() {
        return CharacteristicsUtils.hashCode(this);
    }

    @Override
    @SuppressWarnings("array.access.unsafe.high") // The array has one cell per characteristic
    public String toString() {
        final StringBuilder sb = new StringBuilder("ImmutableCharacteristics{");
        boolean first = true;

        for (Characteristic characteristic : CHARACTERISTICS) {
            final int value = values[characteristic.ordinal()];

            if (value != 0) {
                if (!first) {
                    sb.append(", ");
                }

                sb.append(characteristic).append('=').append(value);
                first = false;
            }
        }

        return sb.append('}').toString();
    }

    /**
     * Create an immutable copy of the given characteristics
     * If all values are zero, the {@link NullCharacteristics} instance is returned
     *
     * @param characteristics Characteristics to copy. Later changes on this map are not reflected on the copy.
     */
    @SuppressWarnings("array.access.unsafe.high") // The array has one cell per characteristic
    public static Characteristics copyOf(Characteristics characteristics) {
        if (characteristics instanceof ImmutableCharacteristics || characteristics instanceof NullCharacteristics) {
            return characteristics;
        }

        final int[] values = new int[CHARACTERISTICS.length];
        boolean empty = true;

        for (Characteristic characteristic : CHARACTERISTICS) {
            final int value = characteristics.get(characteristic);

            values[characteristic.ordinal()] = value;
            empty = empty && value == 0;
        }

        if (empty) {
            return NullCharacteristics.INSTANCE;
        }

        return new ImmutableCharacteristics(values);
    }
}
