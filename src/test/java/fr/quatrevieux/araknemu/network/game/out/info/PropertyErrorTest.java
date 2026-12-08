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

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class PropertyErrorTest {
    @Test
    void houses() {
        assertEquals("Im132;1", PropertyError.cantOwnMoreHouses(1).toString());
        assertEquals("Im120;", PropertyError.storageAlreadyUsed().toString());
    }

    @Test
    void mountParks() {
        assertEquals("Im196;", PropertyError.cantBuyPublicMountPark().toString());
        assertEquals("Im197;", PropertyError.mountParkNotForSale().toString());
        assertEquals("Im198;", PropertyError.onlyGuildLeaderCanBuyMountPark().toString());
        assertEquals("Im1103;", PropertyError.cantBuyMoreMountParks().toString());
        assertEquals("Im194;", PropertyError.cantSellPublicMountPark().toString());
        assertEquals("Im195;", PropertyError.cantSellNotOwnedMountPark().toString());
        assertSame(PropertyError.mountParkNotForSale(), PropertyError.mountParkNotForSale());
    }
}
