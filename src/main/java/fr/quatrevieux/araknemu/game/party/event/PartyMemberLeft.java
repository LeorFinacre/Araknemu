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

package fr.quatrevieux.araknemu.game.party.event;

import fr.quatrevieux.araknemu.game.party.Party;
import fr.quatrevieux.araknemu.game.player.GamePlayer;

/**
 * A member has left the party (or has been kicked)
 * This event is dispatched on the dispatchers of the remaining members
 */
public final class PartyMemberLeft {
    private final Party party;
    private final GamePlayer member;

    public PartyMemberLeft(Party party, GamePlayer member) {
        this.party = party;
        this.member = member;
    }

    public Party party() {
        return party;
    }

    /**
     * The removed member
     */
    public GamePlayer member() {
        return member;
    }
}
