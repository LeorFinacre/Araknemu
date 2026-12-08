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

package fr.quatrevieux.araknemu.network.game.in.waypoint;

import fr.quatrevieux.araknemu.core.network.parser.Packet;
import fr.quatrevieux.araknemu.core.network.parser.ParsePacketException;
import fr.quatrevieux.araknemu.core.network.parser.SinglePacketParser;
import org.checkerframework.common.value.qual.MinLen;

/**
 * Travel to a known zaap
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Waypoints.as
 */
public final class UseZaap implements Packet {
    private final int mapId;

    public UseZaap(int mapId) {
        this.mapId = mapId;
    }

    /**
     * The map of the destination waypoint
     */
    public int mapId() {
        return mapId;
    }

    public static final class Parser implements SinglePacketParser<UseZaap> {
        @Override
        public UseZaap parse(String input) throws ParsePacketException {
            try {
                return new UseZaap(Integer.parseInt(input));
            } catch (NumberFormatException e) {
                throw new ParsePacketException(code() + input, "Invalid map id", e);
            }
        }

        @Override
        public @MinLen(2) String code() {
            return "WU";
        }
    }
}
