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

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class GuildEmblemTest {
    @Test
    void getters() {
        GuildEmblem emblem = new GuildEmblem(1, 2, 3, 4);

        assertEquals(1, emblem.backgroundId());
        assertEquals(2, emblem.backgroundColor());
        assertEquals(3, emblem.symbolId());
        assertEquals(4, emblem.symbolColor());
    }

    @Test
    void equalsAndHashCode() {
        GuildEmblem emblem = new GuildEmblem(1, 2, 3, 4);

        assertEquals(emblem, emblem);
        assertEquals(new GuildEmblem(1, 2, 3, 4), emblem);
        assertEquals(new GuildEmblem(1, 2, 3, 4).hashCode(), emblem.hashCode());
        assertNotEquals(new GuildEmblem(1, 2, 3, 5), emblem);
        assertNotEquals(new GuildEmblem(2, 1, 3, 4), emblem);
        assertNotEquals(emblem, new Object());
    }

    @Test
    void string() {
        assertEquals("GuildEmblem(1, 2, 3, 4)", new GuildEmblem(1, 2, 3, 4).toString());
    }
}
