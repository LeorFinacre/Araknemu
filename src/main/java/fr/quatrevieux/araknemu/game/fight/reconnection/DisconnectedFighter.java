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

package fr.quatrevieux.araknemu.game.fight.reconnection;

import org.checkerframework.checker.index.qual.NonNegative;

/**
 * Attachment of a fighter whose player has been disconnected during the fight
 *
 * The fighter stays into the fight, and its turns are passed until its player comes back,
 * or until it has missed too many turns.
 */
public final class DisconnectedFighter {
    private @NonNegative int missedTurns = 0;

    /**
     * Count a turn passed while the player was disconnected
     *
     * @return The number of missed turns, including this one
     */
    public @NonNegative int miss() {
        return ++missedTurns;
    }

    /**
     * Number of turns passed since the disconnection
     */
    public @NonNegative int missedTurns() {
        return missedTurns;
    }
}
