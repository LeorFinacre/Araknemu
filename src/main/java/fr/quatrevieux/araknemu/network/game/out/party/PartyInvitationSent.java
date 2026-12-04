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

package fr.quatrevieux.araknemu.network.game.out.party;

/**
 * The party invitation is sent : open the invitation dialog
 * This packet is sent to both inviter and invited players
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Party.as#L39
 */
public final class PartyInvitationSent {
    private final String inviterName;
    private final String targetName;

    public PartyInvitationSent(String inviterName, String targetName) {
        this.inviterName = inviterName;
        this.targetName = targetName;
    }

    @Override
    public String toString() {
        return "PIK" + inviterName + "|" + targetName;
    }
}
