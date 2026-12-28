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

package fr.quatrevieux.araknemu.game.player.alignment;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DishonorSanctionTest {
    @Test
    void pointsOfTheClientSanctions() {
        assertEquals(1, DishonorSanction.BANK.points());
        assertEquals(1, DishonorSanction.ALIGNMENT_CHANNEL.points());
        assertEquals(1, DishonorSanction.PRISM.points());
        assertEquals(2, DishonorSanction.ZAAPI.points());
        assertEquals(3, DishonorSanction.ZAAP.points());
        assertEquals(4, DishonorSanction.MERCHANT_MODE.points());
        assertEquals(5, DishonorSanction.MARKETPLACE.points());
        assertEquals(5, DishonorSanction.MOUNT_SHED.points());
    }

    @Test
    void appliesTo() {
        assertFalse(DishonorSanction.ZAAP.appliesTo(0));
        assertFalse(DishonorSanction.ZAAP.appliesTo(2));
        assertTrue(DishonorSanction.ZAAP.appliesTo(3));
        assertTrue(DishonorSanction.ZAAP.appliesTo(500));
    }
}
