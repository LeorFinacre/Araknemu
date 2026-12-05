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

package fr.quatrevieux.araknemu.network.game.in.house;

import fr.quatrevieux.araknemu.core.network.parser.Packet;
import fr.quatrevieux.araknemu.core.network.parser.ParsePacketException;
import fr.quatrevieux.araknemu.core.network.parser.SinglePacketParser;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.common.value.qual.MinLen;

/**
 * Change the sale price of the house of the current dialog
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Houses.as
 */
public final class SellHouse implements Packet {
    private final @NonNegative long price;

    public SellHouse(@NonNegative long price) {
        this.price = price;
    }

    /**
     * The new sale price. 0 to remove the house from sale.
     */
    public @NonNegative long price() {
        return price;
    }

    public static final class Parser implements SinglePacketParser<SellHouse> {
        @Override
        public SellHouse parse(String input) throws ParsePacketException {
            final long price;

            try {
                price = Long.parseLong(input);
            } catch (NumberFormatException e) {
                throw new ParsePacketException(code() + input, "Invalid price", e);
            }

            if (price < 0) {
                throw new ParsePacketException(code() + input, "The price must be positive");
            }

            return new SellHouse(price);
        }

        @Override
        public @MinLen(2) String code() {
            return "hS";
        }
    }
}
