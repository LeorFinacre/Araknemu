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

package fr.quatrevieux.araknemu.network.game.in.mount;

import fr.quatrevieux.araknemu.core.network.parser.Packet;
import fr.quatrevieux.araknemu.core.network.parser.ParsePacketException;
import fr.quatrevieux.araknemu.core.network.parser.SinglePacketParser;
import org.checkerframework.common.value.qual.MinLen;

/**
 * Ask the details of a mount, from a certificate
 *
 * Format : Rd[mount id]|[time]
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Mount.as#L35
 */
public final class MountDetailsRequest implements Packet {
    private final int mountId;

    public MountDetailsRequest(int mountId) {
        this.mountId = mountId;
    }

    public int mountId() {
        return mountId;
    }

    public static final class Parser implements SinglePacketParser<MountDetailsRequest> {
        @Override
        public MountDetailsRequest parse(String input) throws ParsePacketException {
            try {
                final int separator = input.indexOf('|');

                return new MountDetailsRequest(Integer.parseInt(separator >= 0 ? input.substring(0, separator) : input));
            } catch (NumberFormatException e) {
                throw new ParsePacketException(code() + input, "Invalid mount id", e);
            }
        }

        @Override
        public @MinLen(2) String code() {
            return "Rd";
        }
    }
}
