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
 * Start or stop following a member, for the player itself (PF) or for all the party members (PG)
 * Format: PF[+-][member id] or PG[+-][member id]
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Party.as#L28
 */
public final class FollowMemberRequest implements Packet {
    private final boolean start;
    private final int memberId;
    private final boolean all;

    public FollowMemberRequest(boolean start, int memberId, boolean all) {
        this.start = start;
        this.memberId = memberId;
        this.all = all;
    }

    /**
     * true to start following, false to stop
     */
    public boolean start() {
        return start;
    }

    /**
     * The followed member id
     */
    public int memberId() {
        return memberId;
    }

    /**
     * Is the action performed for all party members ("follow me all")
     */
    public boolean all() {
        return all;
    }

    public static final class Parser implements SinglePacketParser<FollowMemberRequest> {
        private final boolean all;

        /**
         * @param all true for parse the "follow all" packet (PG), false for the single follow packet (PF)
         */
        public Parser(boolean all) {
            this.all = all;
        }

        @Override
        public FollowMemberRequest parse(String input) throws ParsePacketException {
            if (input.length() < 2 || (input.charAt(0) != '+' && input.charAt(0) != '-')) {
                throw new ParsePacketException(code() + input, "Invalid follow packet");
            }

            try {
                return new FollowMemberRequest(input.charAt(0) == '+', Integer.parseInt(input.substring(1)), all);
            } catch (NumberFormatException e) {
                throw new ParsePacketException(code() + input, "Invalid member id", e);
            }
        }

        @Override
        public @MinLen(2) String code() {
            return all ? "PG" : "PF";
        }
    }
}
