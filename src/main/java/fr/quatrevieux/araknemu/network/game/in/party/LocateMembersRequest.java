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

package fr.quatrevieux.araknemu.network.game.in.party;

import fr.quatrevieux.araknemu.core.network.parser.Packet;
import fr.quatrevieux.araknemu.core.network.parser.ParsePacketException;
import fr.quatrevieux.araknemu.core.network.parser.SinglePacketParser;
import org.checkerframework.common.value.qual.MinLen;

/**
 * Ask the position of all party members
 * Format: PW
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Party.as#L32
 */
public final class LocateMembersRequest implements Packet {
    public static final class Parser implements SinglePacketParser<LocateMembersRequest> {
        @Override
        public LocateMembersRequest parse(String input) throws ParsePacketException {
            return new LocateMembersRequest();
        }

        @Override
        public @MinLen(2) String code() {
            return "PW";
        }
    }
}
