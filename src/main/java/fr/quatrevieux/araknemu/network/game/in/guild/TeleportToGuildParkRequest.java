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
 * Teleport to a mount park of the guild, using a guild park potion
 *
 * Format : gf[map id of the park]
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Guild.as#L117
 */
public final class TeleportToGuildParkRequest implements Packet {
    private final int mapId;

    public TeleportToGuildParkRequest(int mapId) {
        this.mapId = mapId;
    }

    public int mapId() {
        return mapId;
    }

    public static final class Parser implements SinglePacketParser<TeleportToGuildParkRequest> {
        @Override
        public TeleportToGuildParkRequest parse(String input) throws ParsePacketException {
            try {
                return new TeleportToGuildParkRequest(Integer.parseInt(input));
            } catch (NumberFormatException e) {
                throw new ParsePacketException(code() + input, "Invalid park id", e);
            }
        }

        @Override
        public @MinLen(2) String code() {
            return "gf";
        }
    }
}
