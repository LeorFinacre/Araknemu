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
 * Teleport to a house shared with the guild, using a guild hearth potion
 *
 * Format : gh[house id]
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Guild.as#L113
 */
public final class TeleportToGuildHouseRequest implements Packet {
    private final int houseId;

    public TeleportToGuildHouseRequest(int houseId) {
        this.houseId = houseId;
    }

    public int houseId() {
        return houseId;
    }

    public static final class Parser implements SinglePacketParser<TeleportToGuildHouseRequest> {
        @Override
        public TeleportToGuildHouseRequest parse(String input) throws ParsePacketException {
            try {
                return new TeleportToGuildHouseRequest(Integer.parseInt(input));
            } catch (NumberFormatException e) {
                throw new ParsePacketException(code() + input, "Invalid house id", e);
            }
        }

        @Override
        public @MinLen(2) String code() {
            return "gh";
        }
    }
}
