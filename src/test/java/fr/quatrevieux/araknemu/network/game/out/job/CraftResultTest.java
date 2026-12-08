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

package fr.quatrevieux.araknemu.network.game.out.job;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CraftResultTest {
    @Test
    void packets() {
        assertEquals("EcK;459", CraftResult.success(459).toString());
        assertEquals("EcEF", CraftResult.failed().toString());
        assertEquals("EcEI", CraftResult.invalidRecipe().toString());
        assertEquals("IO5|+459", CraftIcon.success(5, 459).toString());
        assertEquals("IO5|-459", CraftIcon.failed(5, 459).toString());
        assertEquals("IO5|-", CraftIcon.invalidRecipe(5).toString());
    }
}
