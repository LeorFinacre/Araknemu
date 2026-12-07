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

package fr.quatrevieux.araknemu.network.game.in.exchange.movement;

import fr.quatrevieux.araknemu.core.network.parser.Packet;
import fr.quatrevieux.araknemu.core.network.parser.PacketTokenizer;
import fr.quatrevieux.araknemu.core.network.parser.ParsePacketException;
import fr.quatrevieux.araknemu.core.network.parser.SinglePacketParser;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.common.value.qual.MinLen;

/**
 * Change the payment of a secure craft
 *
 * Format :
 * - EP[payment]O[+-][item entry id]|[quantity] : add or remove an item
 * - EP[payment]G[kamas] : set the kamas
 *
 * The payment is 1 for the payment, and 2 for the payment given only on success
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Exchange.as#L60
 */
public final class PaymentMovement implements Packet {
    private final int payment;
    private final boolean kamas;
    private final int id;
    private final long quantity;

    public PaymentMovement(int payment, boolean kamas, int id, long quantity) {
        this.payment = payment;
        this.kamas = kamas;
        this.id = id;
        this.quantity = quantity;
    }

    /**
     * The payment : 1 for the payment, 2 for the payment given only on success
     */
    public int payment() {
        return payment;
    }

    /**
     * Is a kamas movement ?
     */
    public boolean kamas() {
        return kamas;
    }

    /**
     * The inventory entry id. 0 for kamas
     */
    public int id() {
        return id;
    }

    /**
     * The quantity to add (negative to remove) for items, or the new kamas value
     */
    public long quantity() {
        return quantity;
    }

    public static final class Parser implements SinglePacketParser<PaymentMovement> {
        @Override
        public PaymentMovement parse(String input) throws ParsePacketException {
            if (input.length() < 3) {
                throw new ParsePacketException(code() + input, "Invalid payment movement");
            }

            final int payment = input.charAt(0) - '0';
            final char type = input.charAt(1);

            if (payment != 1 && payment != 2) {
                throw new ParsePacketException(code() + input, "Invalid payment");
            }

            try {
                if (type == 'G') {
                    final @NonNegative long kamas = Math.max(Long.parseLong(input.substring(2)), 0);

                    return new PaymentMovement(payment, true, 0, kamas);
                }

                if (type == 'O') {
                    final int sign = input.charAt(2) == '-' ? -1 : 1;
                    final PacketTokenizer tokenizer = new PacketTokenizer(code(), input.substring(3), '|');

                    return new PaymentMovement(payment, false, tokenizer.nextInt(), sign * tokenizer.nextNonNegativeInt());
                }
            } catch (NumberFormatException e) {
                throw new ParsePacketException(code() + input, "Invalid number", e);
            }

            throw new ParsePacketException(code() + input, "Invalid payment movement");
        }

        @Override
        public @MinLen(2) String code() {
            return "EP";
        }
    }
}
