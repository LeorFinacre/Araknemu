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
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class ImmutableCharacteristicsTest {
    @Test
    void copyOfShouldCopyValues() {
        DefaultCharacteristics source = new DefaultCharacteristics();
        source.set(Characteristic.ACTION_POINT, 6);
        source.set(Characteristic.STRENGTH, -15);

        Characteristics copy = ImmutableCharacteristics.copyOf(source);

        assertEquals(6, copy.get(Characteristic.ACTION_POINT));
        assertEquals(-15, copy.get(Characteristic.STRENGTH));
        assertEquals(0, copy.get(Characteristic.MOVEMENT_POINT));
    }

    @Test
    void copyOfShouldNotReflectLaterChanges() {
        DefaultCharacteristics source = new DefaultCharacteristics();
        source.set(Characteristic.ACTION_POINT, 6);

        Characteristics copy = ImmutableCharacteristics.copyOf(source);
        source.set(Characteristic.ACTION_POINT, 12);

        assertEquals(6, copy.get(Characteristic.ACTION_POINT));
    }

    @Test
    void copyOfEmptyShouldReturnNullCharacteristics() {
        assertSame(NullCharacteristics.INSTANCE, ImmutableCharacteristics.copyOf(new DefaultCharacteristics()));
    }

    @Test
    void copyOfImmutableShouldReturnSameInstance() {
        DefaultCharacteristics source = new DefaultCharacteristics();
        source.set(Characteristic.ACTION_POINT, 6);

        Characteristics copy = ImmutableCharacteristics.copyOf(source);

        assertSame(copy, ImmutableCharacteristics.copyOf(copy));
        assertSame(NullCharacteristics.INSTANCE, ImmutableCharacteristics.copyOf(NullCharacteristics.INSTANCE));
    }

    @Test
    void equalsAndHashCodeWithDefaultCharacteristics() {
        DefaultCharacteristics source = new DefaultCharacteristics();
        source.set(Characteristic.ACTION_POINT, 6);
        source.set(Characteristic.WISDOM, 50);

        Characteristics copy = ImmutableCharacteristics.copyOf(source);

        assertEquals(source, copy);
        assertEquals(copy, source);
        assertEquals(source.hashCode(), copy.hashCode());

        source.set(Characteristic.WISDOM, 51);

        assertNotEquals(source, copy);
        assertNotEquals(copy, source);
        assertNotEquals(copy, new Object());
    }

    @Test
    void string() {
        DefaultCharacteristics source = new DefaultCharacteristics();
        source.set(Characteristic.ACTION_POINT, 6);
        source.set(Characteristic.WISDOM, 50);

        assertEquals("ImmutableCharacteristics{ACTION_POINT=6, WISDOM=50}", ImmutableCharacteristics.copyOf(source).toString());
    }
}
