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

import org.checkerframework.checker.index.qual.NonNegative;

/**
 * The sale price of the house has been changed by its owner
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Houses.as
 */
public final class HouseSalePriceChanged {
    private final int houseId;
    private final @NonNegative long price;

    /**
     * @param houseId The house id
     * @param price The new sale price. 0 if the house is no longer for sale.
     */
    public HouseSalePriceChanged(int houseId, @NonNegative long price) {
        this.houseId = houseId;
        this.price = price;
    }

    @Override
    public String toString() {
        return "hSK" + houseId + "|" + price;
    }
}
