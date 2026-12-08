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

package fr.quatrevieux.araknemu.network.game.out.mountpark;

import org.checkerframework.checker.index.qual.NonNegative;

/**
 * Open the mount park purchase or sale dialog
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Mount.as
 */
public final class OpenMountParkSale {
    private final @NonNegative long price;
    private final @NonNegative long defaultPrice;

    /**
     * @param price The current price of the park
     * @param defaultPrice The price proposed to the owner if the park is not for sale
     */
    public OpenMountParkSale(@NonNegative long price, @NonNegative long defaultPrice) {
        this.price = price;
        this.defaultPrice = defaultPrice;
    }

    @Override
    public String toString() {
        return "RD" + price + "|" + defaultPrice;
    }
}
