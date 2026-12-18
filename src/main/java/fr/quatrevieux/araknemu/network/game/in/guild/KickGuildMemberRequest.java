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
 * Kick a member from the guild
 * If the name is the current player name, the player will leave the guild
 *
 * Format: gK[member name]
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Guild.as#L69
 */
public final class KickGuildMemberRequest implements Packet {
    private final String name;

    public KickGuildMemberRequest(String name) {
        this.name = name;
    }

    /**
     * The name of the member to kick
     */
    public String name() {
        return name;
    }

    public static final class Parser implements SinglePacketParser<KickGuildMemberRequest> {
        @Override
        public KickGuildMemberRequest parse(String input) throws ParsePacketException {
            return new KickGuildMemberRequest(input);
        }

        @Override
        public @MinLen(2) String code() {
            return "gK";
        }
    }
}
