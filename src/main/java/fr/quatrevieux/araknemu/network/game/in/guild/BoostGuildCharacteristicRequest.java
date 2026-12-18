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
 * Boost a tax collector characteristic of the guild
 *
 * Format: gB[characteristic code]
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Guild.as#L91
 */
public final class BoostGuildCharacteristicRequest implements Packet {
    private final char characteristic;

    public BoostGuildCharacteristicRequest(char characteristic) {
        this.characteristic = characteristic;
    }

    /**
     * The characteristic code
     *
     * @see fr.quatrevieux.araknemu.game.guild.GuildBoost#byCode(char)
     */
    public char characteristic() {
        return characteristic;
    }

    public static final class Parser implements SinglePacketParser<BoostGuildCharacteristicRequest> {
        @Override
        public BoostGuildCharacteristicRequest parse(String input) throws ParsePacketException {
            if (input.length() != 1) {
                throw new ParsePacketException(code() + input, "Invalid characteristic");
            }

            return new BoostGuildCharacteristicRequest(input.charAt(0));
        }

        @Override
        public @MinLen(2) String code() {
            return "gB";
        }
    }
}
