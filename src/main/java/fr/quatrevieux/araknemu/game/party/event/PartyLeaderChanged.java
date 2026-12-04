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

/**
 * A new leader has been designated, because the previous one has left the party
 * This event is dispatched on the dispatchers of all members
 */
public final class PartyLeaderChanged {
    private final Party party;

    public PartyLeaderChanged(Party party) {
        this.party = party;
    }

    public Party party() {
        return party;
    }
}
