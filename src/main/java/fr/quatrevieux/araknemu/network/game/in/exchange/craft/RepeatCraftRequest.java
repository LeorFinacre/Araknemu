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

package fr.quatrevieux.araknemu.network.game.in.exchange.craft;

import fr.quatrevieux.araknemu.core.network.parser.Packet;
import fr.quatrevieux.araknemu.core.network.parser.ParsePacketException;
import fr.quatrevieux.araknemu.core.network.parser.SinglePacketParser;
import org.checkerframework.common.value.qual.MinLen;

/**
 * Repeat the last craft
 * This packet is sent just after the exchange ready packet, which performs the first craft
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Exchange.as
 */
public final class RepeatCraftRequest implements Packet {
    private final int count;

    public RepeatCraftRequest(int count) {
        this.count = count;
    }

    /**
     * Number of crafts to perform, without the first one
     */
    public int count() {
        return count;
    }

    public static final class Parser implements SinglePacketParser<RepeatCraftRequest> {
        @Override
        public RepeatCraftRequest parse(String input) throws ParsePacketException {
            try {
                return new RepeatCraftRequest(Integer.parseInt(input));
            } catch (NumberFormatException e) {
                throw new ParsePacketException(code() + input, "Invalid repeat count", e);
            }
        }

        @Override
        public @MinLen(2) String code() {
            return "EMR";
        }
    }
}
