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

package fr.quatrevieux.araknemu.data.living.entity.conquest;

import fr.quatrevieux.araknemu.data.constant.Alignment;

import java.time.Instant;

/**
 * A player imprisoned into the prison of an alignment city
 *
 * @see fr.quatrevieux.araknemu.game.conquest.prison.PrisonService
 */
public final class Prisoner {
    private final int playerId;
    private final Alignment prison;
    private final Instant imprisonmentDate;

    /**
     * @param playerId The imprisoned player
     * @param prison The alignment of the prison (i.e. the enemy alignment of the player)
     * @param imprisonmentDate The date of the imprisonment
     */
    public Prisoner(int playerId, Alignment prison, Instant imprisonmentDate) {
        this.playerId = playerId;
        this.prison = prison;
        this.imprisonmentDate = imprisonmentDate;
    }

    /**
     * The imprisoned player id
     */
    public int playerId() {
        return playerId;
    }

    /**
     * The alignment of the prison : bontarian or brakmarian
     */
    public Alignment prison() {
        return prison;
    }

    /**
     * The date of the imprisonment
     */
    public Instant imprisonmentDate() {
        return imprisonmentDate;
    }
}
