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

package fr.quatrevieux.araknemu.data.transformer;

import fr.quatrevieux.araknemu.data.constant.Characteristic;
import fr.quatrevieux.araknemu.game.world.creature.characteristics.Characteristics;
import fr.quatrevieux.araknemu.game.world.creature.characteristics.ImmutableCharacteristics;
import fr.quatrevieux.araknemu.game.world.creature.characteristics.NullCharacteristics;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class ImmutableCharacteristicsTransformerTest {
    @Test
    void unserializeNull() {
        assertNull(new ImmutableCharacteristicsTransformer().unserialize(null));
    }

    @Test
    void unserializeEmpty() {
        assertSame(NullCharacteristics.INSTANCE, new ImmutableCharacteristicsTransformer().unserialize(""));
    }

    @Test
    void unserialize() {
        Characteristics characteristics = new ImmutableCharacteristicsTransformer().unserialize("8:6;9:3;");

        assertInstanceOf(ImmutableCharacteristics.class, characteristics);
        assertEquals(6, characteristics.get(Characteristic.ACTION_POINT));
        assertEquals(3, characteristics.get(Characteristic.MOVEMENT_POINT));
        assertEquals(0, characteristics.get(Characteristic.STRENGTH));
    }

    @Test
    void unserializeShouldBeCached() {
        ImmutableCharacteristicsTransformer transformer = new ImmutableCharacteristicsTransformer();

        assertSame(transformer.unserialize("8:6;9:3;"), transformer.unserialize("8:6;9:3;"));
        assertNotSame(transformer.unserialize("8:6;9:3;"), transformer.unserialize("8:6;9:4;"));
    }

    @Test
    void serialize() {
        ImmutableCharacteristicsTransformer transformer = new ImmutableCharacteristicsTransformer();

        assertEquals("8:6;9:3;", transformer.serialize(transformer.unserialize("8:6;9:3;")));
        assertNull(transformer.serialize(null));
    }
}
