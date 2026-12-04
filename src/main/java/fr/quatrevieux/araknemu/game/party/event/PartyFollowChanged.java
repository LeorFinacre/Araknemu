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
 * The player starts or stops following a member of its party
 * This event is dispatched on the dispatcher of the follower
 */
public final class PartyFollowChanged {
    private final Party party;
    private final @Nullable GamePlayer followed;

    /**
     * @param party The party
     * @param followed The followed member, or null if the player stops following
     */
    public PartyFollowChanged(Party party, @Nullable GamePlayer followed) {
        this.party = party;
        this.followed = followed;
    }

    public Party party() {
        return party;
    }

    /**
     * The followed member
     * Null if the player stops following
     */
    public @Nullable GamePlayer followed() {
        return followed;
    }
}
