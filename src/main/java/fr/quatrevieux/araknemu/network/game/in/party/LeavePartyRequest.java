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
 * Leave the party, or kick a member if a player id is given
 * Format: PV[member id]
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Party.as#L23
 */
public final class LeavePartyRequest implements Packet {
    private final int memberId;

    /**
     * @param memberId The member to kick, or 0 to leave the party
     */
    public LeavePartyRequest(int memberId) {
        this.memberId = memberId;
    }

    /**
     * The id of the member to kick
     * 0 if the player wants to leave the party
     */
    public int memberId() {
        return memberId;
    }

    /**
     * Check if the request is a kick (i.e. a member id is given)
     */
    public boolean isKick() {
        return memberId != 0;
    }

    public static final class Parser implements SinglePacketParser<LeavePartyRequest> {
        @Override
        public LeavePartyRequest parse(String input) throws ParsePacketException {
            if (input.isEmpty()) {
                return new LeavePartyRequest(0);
            }

            try {
                return new LeavePartyRequest(Integer.parseInt(input));
            } catch (NumberFormatException e) {
                throw new ParsePacketException(code() + input, "Invalid member id", e);
            }
        }

        @Override
        public @MinLen(2) String code() {
            return "PV";
        }
    }
}
