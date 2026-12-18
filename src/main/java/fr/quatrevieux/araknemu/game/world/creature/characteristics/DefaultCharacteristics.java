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
 * Copyright (c) 2017-2019 Vincent Quatrevieux
 */

package fr.quatrevieux.araknemu.game.world.creature.characteristics;

import fr.quatrevieux.araknemu.data.constant.Characteristic;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Simple implementation for characteristics map
 *
 * Values are stored into an array indexed by the characteristic ordinal, to avoid boxing
 */
public final class DefaultCharacteristics implements MutableCharacteristics {
    private static final Characteristic[] CHARACTERISTICS = Characteristic.values();

    private final int[] values = new int[CHARACTERISTICS.length];

    @Override
    @SuppressWarnings("array.access.unsafe.high") // The array has one cell per characteristic
    public int get(Characteristic characteristic) {
        return values[characteristic.ordinal()];
    }

    @Override
    @SuppressWarnings("array.access.unsafe.high") // The array has one cell per characteristic
    public void set(Characteristic characteristic, int value) {
        values[characteristic.ordinal()] = value;
    }

    @Override
    @SuppressWarnings("array.access.unsafe.high") // The array has one cell per characteristic
    public void add(Characteristic characteristic, int value) {
        values[characteristic.ordinal()] += value;
    }

    @Override
    public boolean equals(@Nullable Object obj) {
        if (obj == this) {
            return true;
        }

        if (obj instanceof Characteristics) {
            return equals((Characteristics) obj);
        }

        return false;
    }

    /**
     * Check equality from two abstract characteristics map
     *
     * Two characteristics map are equals if and only if all characteristic values are equals
     */
    public boolean equals(Characteristics other) {
        return CharacteristicsUtils.equals(this, other);
    }

    @Override
    public int hashCode() {
        return CharacteristicsUtils.hashCode(this);
    }
}
