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
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GuildSpellsTransformerTest {
    private final GuildSpellsTransformer transformer = new GuildSpellsTransformer();

    @Test
    void serialize() {
        Map<Integer, Integer> spells = new LinkedHashMap<>();
        spells.put(462, 0);
        spells.put(461, 3);

        assertEquals("", transformer.serialize(null));
        assertEquals("", transformer.serialize(new LinkedHashMap<>()));
        assertEquals("462:0,461:3", transformer.serialize(spells));
    }

    @Test
    void unserialize() {
        assertTrue(transformer.unserialize(null).isEmpty());
        assertTrue(transformer.unserialize("").isEmpty());

        Map<Integer, Integer> spells = transformer.unserialize("462:0,461:3");

        assertEquals(2, spells.size());
        assertEquals(0, spells.get(462));
        assertEquals(3, spells.get(461));
        assertEquals(462, spells.keySet().iterator().next());
    }

    @Test
    void unserializeInvalid() {
        assertThrows(TransformerException.class, () -> transformer.unserialize("462"));
        assertThrows(TransformerException.class, () -> transformer.unserialize("462:a"));
    }
}
