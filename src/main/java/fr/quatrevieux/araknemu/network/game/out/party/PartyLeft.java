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

import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * The player has left its party : close the party panel
 * If the player has been kicked, the id of the leader is given
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Party.as#L140
 */
public final class PartyLeft {
    private final @Nullable Integer kickedBy;

    /**
     * @param kickedBy The id of the leader who performs the kick, or null if the player has left the party by itself
     */
    public PartyLeft(@Nullable Integer kickedBy) {
        this.kickedBy = kickedBy;
    }

    @Override
    public String toString() {
        return kickedBy == null ? "PV" : "PV" + kickedBy;
    }
}
