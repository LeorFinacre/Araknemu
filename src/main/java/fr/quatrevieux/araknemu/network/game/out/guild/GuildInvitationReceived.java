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

package fr.quatrevieux.araknemu.network.game.out.guild;

/**
 * The player is invited into a guild (packet sent to the target)
 *
 * Format: gJr[inviter id]|[inviter name]|[guild name]
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Guild.as#L533
 */
public final class GuildInvitationReceived {
    private final int inviterId;
    private final String inviterName;
    private final String guildName;

    public GuildInvitationReceived(int inviterId, String inviterName, String guildName) {
        this.inviterId = inviterId;
        this.inviterName = inviterName;
        this.guildName = guildName;
    }

    @Override
    public String toString() {
        return "gJr" + inviterId + "|" + inviterName + "|" + guildName;
    }
}
