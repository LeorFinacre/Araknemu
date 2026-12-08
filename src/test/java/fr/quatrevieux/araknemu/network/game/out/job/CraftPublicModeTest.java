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

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CraftPublicModeTest {
    @Test
    void packets() {
        assertEquals("EW+", CraftPublicMode.enabled().toString());
        assertEquals("EW-", CraftPublicMode.disabled().toString());
        assertEquals("EW+12|101;102", CraftPublicMode.crafter(12, Arrays.asList(101, 102)).toString());
        assertEquals("EW-12", CraftPublicMode.notCrafter(12).toString());
        assertEquals("Ej+2", new CrafterReference(true, 2).toString());
        assertEquals("Ej-2", new CrafterReference(false, 2).toString());
    }
}
