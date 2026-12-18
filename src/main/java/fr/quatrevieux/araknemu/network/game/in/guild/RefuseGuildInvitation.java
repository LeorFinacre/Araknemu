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
 * Refuse or cancel the guild invitation
 *
 * Format: gJE[inviter id]
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Guild.as#L41
 */
public final class RefuseGuildInvitation implements Packet {
    private final int inviterId;

    public RefuseGuildInvitation(int inviterId) {
        this.inviterId = inviterId;
    }

    /**
     * The id of the player who sends the invitation
     */
    public int inviterId() {
        return inviterId;
    }

    public static final class Parser implements SinglePacketParser<RefuseGuildInvitation> {
        @Override
        public RefuseGuildInvitation parse(String input) throws ParsePacketException {
            try {
                return new RefuseGuildInvitation(Integer.parseInt(input));
            } catch (NumberFormatException e) {
                throw new ParsePacketException(code() + input, "Invalid inviter id", e);
            }
        }

        @Override
        public @MinLen(2) String code() {
            return "gJE";
        }
    }
}
