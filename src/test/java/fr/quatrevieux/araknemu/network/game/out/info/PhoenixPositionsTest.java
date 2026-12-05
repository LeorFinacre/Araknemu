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

package fr.quatrevieux.araknemu.network.game.out.info;

import fr.quatrevieux.araknemu.game.player.energy.Phoenix;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PhoenixPositionsTest {
    @Test
    void generate() {
        assertEquals(
            "IH-11;-54;3360;1;0;|2;-12;8534;1;0;",
            new PhoenixPositions(Arrays.asList(new Phoenix(3360, 279, -11, -54), new Phoenix(8534, 252, 2, -12))).toString()
        );
    }

    @Test
    void empty() {
        assertEquals("IH", new PhoenixPositions(Collections.emptyList()).toString());
    }
}
