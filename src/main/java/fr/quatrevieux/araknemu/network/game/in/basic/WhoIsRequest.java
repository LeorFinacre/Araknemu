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

package fr.quatrevieux.araknemu.network.game.in.basic;

import fr.quatrevieux.araknemu.core.network.parser.Packet;
import fr.quatrevieux.araknemu.core.network.parser.ParsePacketException;
import fr.quatrevieux.araknemu.core.network.parser.SinglePacketParser;
import org.checkerframework.common.value.qual.MinLen;

/**
 * Ask information about a connected player ("whois")
 * Format: BW[character name or account pseudo]
 * An empty name means the current player ("whoami")
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Basics.as#L35
 */
public final class WhoIsRequest implements Packet {
    private final String name;

    public WhoIsRequest(String name) {
        this.name = name;
    }

    /**
     * The requested character name or account pseudo
     * Empty for the current player
     */
    public String name() {
        return name;
    }

    public static final class Parser implements SinglePacketParser<WhoIsRequest> {
        @Override
        public WhoIsRequest parse(String input) throws ParsePacketException {
            return new WhoIsRequest(input);
        }

        @Override
        public @MinLen(2) String code() {
            return "BW";
        }
    }
}
