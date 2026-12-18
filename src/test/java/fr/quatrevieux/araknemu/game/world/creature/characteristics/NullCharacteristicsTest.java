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

class NullCharacteristicsTest {
    @Test
    void getShouldAlwaysReturnZero() {
        for (Characteristic characteristic : Characteristic.values()) {
            assertEquals(0, NullCharacteristics.INSTANCE.get(characteristic));
        }
    }

    @Test
    void equalsAndHashCode() {
        assertEquals(NullCharacteristics.INSTANCE, new DefaultCharacteristics());
        assertEquals(new DefaultCharacteristics(), NullCharacteristics.INSTANCE);
        assertEquals(new DefaultCharacteristics().hashCode(), NullCharacteristics.INSTANCE.hashCode());

        DefaultCharacteristics other = new DefaultCharacteristics();
        other.set(Characteristic.LUCK, 1);

        assertNotEquals(NullCharacteristics.INSTANCE, other);
        assertNotEquals(NullCharacteristics.INSTANCE, new Object());
    }
}
