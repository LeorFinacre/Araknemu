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

package fr.quatrevieux.araknemu.network.game.out.exchange.store;

import java.math.BigDecimal;

/**
 * Ask the player to confirm the merchant mode, displaying the tax to pay
 *
 * Format: Eq[total price]|[tax rate, in per mille]|[tax to pay]
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Exchange.as#L269
 */
public final class MerchantModeTax {
    private final long totalPrice;
    private final double taxRate;
    private final long tax;

    /**
     * @param totalPrice The price of all items of the store
     * @param taxRate The tax rate (e.g. 0.001 for 0.1%)
     * @param tax The tax to pay
     */
    public MerchantModeTax(long totalPrice, double taxRate, long tax) {
        this.totalPrice = totalPrice;
        this.taxRate = taxRate;
        this.tax = tax;
    }

    @Override
    public String toString() {
        // The client divides the rate by 10 to display a percentage
        final String formattedRate = BigDecimal.valueOf(taxRate).movePointRight(3).stripTrailingZeros().toPlainString();

        return "Eq" + totalPrice + "|" + formattedRate + "|" + tax;
    }
}
