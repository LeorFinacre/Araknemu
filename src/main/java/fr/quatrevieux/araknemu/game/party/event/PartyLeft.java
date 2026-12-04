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
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * The player has left its party, has been kicked, or the party is dissolved
 * This event is dispatched on the dispatcher of the removed member
 */
public final class PartyLeft {
    private final Party party;
    private final @Nullable GamePlayer kickedBy;

    /**
     * @param party The left party
     * @param kickedBy The leader who performs the kick, or null if the player has left the party by itself (or the party is dissolved)
     */
    public PartyLeft(Party party, @Nullable GamePlayer kickedBy) {
        this.party = party;
        this.kickedBy = kickedBy;
    }

    public Party party() {
        return party;
    }

    /**
     * The leader who performs the kick
     * Null if the player has left the party by itself, or if the party is dissolved
     */
    public @Nullable GamePlayer kickedBy() {
        return kickedBy;
    }
}
