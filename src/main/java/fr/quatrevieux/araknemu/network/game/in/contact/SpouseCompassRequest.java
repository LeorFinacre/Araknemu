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

package fr.quatrevieux.araknemu.network.game.in.contact;

import fr.quatrevieux.araknemu.core.network.parser.Packet;
import fr.quatrevieux.araknemu.core.network.parser.ParsePacketException;
import fr.quatrevieux.araknemu.core.network.parser.SinglePacketParser;
import org.checkerframework.common.value.qual.MinLen;

/**
 * Start or stop following the spouse with the compass
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Friends.as#L49
 */
public final class SpouseCompassRequest implements Packet {
    private final boolean follow;

    public SpouseCompassRequest(boolean follow) {
        this.follow = follow;
    }

    /**
     * @return true to start following the spouse, false to stop
     */
    public boolean follow() {
        return follow;
    }

    public static final class Parser implements SinglePacketParser<SpouseCompassRequest> {
        @Override
        public SpouseCompassRequest parse(String input) throws ParsePacketException {
            switch (input) {
                case "+":
                    return new SpouseCompassRequest(true);

                case "-":
                    return new SpouseCompassRequest(false);

                default:
                    throw new ParsePacketException(code() + input, "Expects + or -");
            }
        }

        @Override
        public @MinLen(2) String code() {
            return "FJC";
        }
    }
}
