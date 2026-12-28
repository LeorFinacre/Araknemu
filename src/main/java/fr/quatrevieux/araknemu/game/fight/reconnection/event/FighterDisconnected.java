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

package fr.quatrevieux.araknemu.game.fight.reconnection.event;

import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;

/**
 * The player of a fighter has been disconnected
 *
 * This event is dispatched on the fight, into the fight thread.
 * If no listener keeps the fighter into the fight (i.e. attaches a {@link fr.quatrevieux.araknemu.game.fight.reconnection.DisconnectedFighter}),
 * the fighter leaves the fight.
 */
public final class FighterDisconnected {
    private final PlayerFighter fighter;

    public FighterDisconnected(PlayerFighter fighter) {
        this.fighter = fighter;
    }

    public PlayerFighter fighter() {
        return fighter;
    }
}
