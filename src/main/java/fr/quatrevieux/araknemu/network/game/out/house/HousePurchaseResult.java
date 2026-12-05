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
 * Result of a house purchase
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Houses.as
 */
public final class HousePurchaseResult {
    private final String packet;

    private HousePurchaseResult(String packet) {
        this.packet = packet;
    }

    @Override
    public String toString() {
        return packet;
    }

    /**
     * The house has been bought
     *
     * @param houseId The house id
     * @param price The paid price
     */
    public static HousePurchaseResult success(int houseId, @NonNegative long price) {
        return new HousePurchaseResult("hBK" + houseId + "|" + price);
    }

    /**
     * The house cannot be bought at the requested price
     *
     * @param price The current price of the house
     */
    public static HousePurchaseResult wrongPrice(@NonNegative long price) {
        return new HousePurchaseResult("hBEC" + price);
    }

    /**
     * The house cannot be bought, without displaying a message
     */
    public static HousePurchaseResult failed() {
        return new HousePurchaseResult("hBE");
    }
}
