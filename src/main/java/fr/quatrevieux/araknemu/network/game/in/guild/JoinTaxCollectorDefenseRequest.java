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

package fr.quatrevieux.araknemu.network.game.in.guild;

import fr.quatrevieux.araknemu.core.network.parser.Packet;
import fr.quatrevieux.araknemu.core.network.parser.ParsePacketException;
import fr.quatrevieux.araknemu.core.network.parser.SinglePacketParser;
import org.checkerframework.common.value.qual.MinLen;

/**
 * Register as defender of an attacked tax collector
 *
 * Format: gTJ[taxCollectorId]
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Guild.as#L101
 */
public final class JoinTaxCollectorDefenseRequest implements Packet {
    private final int taxCollectorId;

    public JoinTaxCollectorDefenseRequest(int taxCollectorId) {
        this.taxCollectorId = taxCollectorId;
    }

    /**
     * The tax collector id (not the sprite id)
     */
    public int taxCollectorId() {
        return taxCollectorId;
    }

    public static final class Parser implements SinglePacketParser<JoinTaxCollectorDefenseRequest> {
        @Override
        public JoinTaxCollectorDefenseRequest parse(String input) throws ParsePacketException {
            try {
                return new JoinTaxCollectorDefenseRequest(Integer.parseInt(input));
            } catch (NumberFormatException e) {
                throw new ParsePacketException(code() + input, "Invalid tax collector id", e);
            }
        }

        @Override
        public @MinLen(2) String code() {
            return "gTJ";
        }
    }
}
