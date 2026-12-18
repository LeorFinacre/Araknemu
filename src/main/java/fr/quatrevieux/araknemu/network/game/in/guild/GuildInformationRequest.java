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
 * Ask for information on a guild panel tab
 *
 * Format: gI[type]
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Guild.as#L29
 */
public final class GuildInformationRequest implements Packet {
    private final Type type;

    public GuildInformationRequest(Type type) {
        this.type = type;
    }

    public Type type() {
        return type;
    }

    public static enum Type {
        GENERAL("G"),
        MEMBERS("M"),
        BOOSTS("B"),
        TAX_COLLECTORS("T"),
        LEAVE_TAX_COLLECTORS("TV"),
        MOUNT_PARKS("F"),
        HOUSES("H");

        private final String code;

        Type(String code) {
            this.code = code;
        }

        public String code() {
            return code;
        }
    }

    public static final class Parser implements SinglePacketParser<GuildInformationRequest> {
        @Override
        public GuildInformationRequest parse(String input) throws ParsePacketException {
            for (Type type : Type.values()) {
                if (type.code.equals(input)) {
                    return new GuildInformationRequest(type);
                }
            }

            throw new ParsePacketException(code() + input, "Invalid guild information type");
        }

        @Override
        public @MinLen(2) String code() {
            return "gI";
        }
    }
}
