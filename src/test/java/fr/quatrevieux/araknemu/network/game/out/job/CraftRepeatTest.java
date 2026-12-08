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

class CraftRepeatTest {
    @Test
    void generate() {
        assertEquals("EA3", CraftRepeat.progress(3).toString());
        assertEquals("Ea1", CraftRepeat.finished().toString());
        assertEquals("Ea2", CraftRepeat.interrupted().toString());
        assertEquals("Ea3", CraftRepeat.missingIngredients().toString());
        assertEquals("Ea4", CraftRepeat.invalidRecipe().toString());
    }
}
