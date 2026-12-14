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

package fr.quatrevieux.araknemu.game.job;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class RareHarvestResourcesTest {
    @Test
    void farmer() {
        assertEquals(2018, RareHarvestResources.rare(289)); // Blé d'Or
        assertEquals(2035, RareHarvestResources.rare(425)); // Chanvre Euphorique
    }

    @Test
    void fisherman() {
        assertEquals(1790, RareHarvestResources.rare(1782)); // Goujon Kiye
        assertEquals(1853, RareHarvestResources.rare(602)); // Requin Marché-Libre
    }

    @Test
    void withoutRareVariant() {
        assertNull(RareHarvestResources.rare(303)); // Bois de Frêne
        assertNull(RareHarvestResources.rare(313)); // Or
        assertNull(RareHarvestResources.rare(405)); // Malt
    }
}
