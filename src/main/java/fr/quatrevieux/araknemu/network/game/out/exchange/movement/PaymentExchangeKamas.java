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

package fr.quatrevieux.araknemu.network.game.out.exchange.movement;

/**
 * Kamas put on the payment of a secure craft
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Exchange.as#L825
 */
public final class PaymentExchangeKamas {
    private final int payment;
    private final long kamas;

    /**
     * @param payment The payment : 1 for the payment, 2 for the payment given only on success
     * @param kamas The kamas
     */
    public PaymentExchangeKamas(int payment, long kamas) {
        this.payment = payment;
        this.kamas = kamas;
    }

    @Override
    public String toString() {
        return "Ep" + payment + ";G" + kamas;
    }
}
