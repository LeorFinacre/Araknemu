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

package fr.quatrevieux.araknemu.network.game.out.house;

import fr.quatrevieux.araknemu.game.exploration.house.GameHouse;

/**
 * Update the list of houses owned by the current account
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Houses.as
 */
public final class HouseList {
    private final GameHouse house;
    private final boolean owned;

    private HouseList(GameHouse house, boolean owned) {
        this.house = house;
        this.owned = owned;
    }

    @Override
    public String toString() {
        if (!owned) {
            return "hL-|" + house.id();
        }

        return "hL+|" + house.id() + ";" + (house.locked() ? "1" : "0") + ";" + (house.forSale() ? "1" : "0");
    }

    /**
     * The house is owned by the current account
     * Also used to update the lock and sale states
     */
    public static HouseList owned(GameHouse house) {
        return new HouseList(house, true);
    }

    /**
     * The house is no longer owned by the current account
     */
    public static HouseList removed(GameHouse house) {
        return new HouseList(house, false);
    }
}
