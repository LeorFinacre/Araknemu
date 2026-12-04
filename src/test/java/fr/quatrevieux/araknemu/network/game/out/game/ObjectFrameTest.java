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

package fr.quatrevieux.araknemu.network.game.out.game;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ObjectFrameTest {
    @Test
    void withoutInteractive() {
        assertEquals("GDF|153;2", new ObjectFrame(153, 2).toString());
    }

    @Test
    void interactive() {
        assertEquals("GDF|413;1;1", new ObjectFrame(413, 1, true).toString());
    }

    @Test
    void notInteractive() {
        assertEquals("GDF|413;3;0", new ObjectFrame(413, 3, false).toString());
    }
}
