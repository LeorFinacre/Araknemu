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

import fr.quatrevieux.araknemu.data.transformer.TransformerException;
import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GuildEmblemTransformerTest {
    private final GuildEmblemTransformer transformer = new GuildEmblemTransformer();

    @Test
    void serialize() {
        assertNull(transformer.serialize(null));
        assertEquals("9,16777215,44,0", transformer.serialize(new GuildEmblem(9, 16777215, 44, 0)));
    }

    @Test
    void unserialize() {
        assertNull(transformer.unserialize(null));
        assertEquals(new GuildEmblem(9, 16777215, 44, 0), transformer.unserialize("9,16777215,44,0"));
    }

    @Test
    void unserializeInvalid() {
        assertThrows(TransformerException.class, () -> transformer.unserialize(""));
        assertThrows(TransformerException.class, () -> transformer.unserialize("1,2,3"));
        assertThrows(TransformerException.class, () -> transformer.unserialize("1,2,3,a"));
        assertThrows(TransformerException.class, () -> transformer.unserialize("1,2,-3,4"));
    }
}
