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
 * Owner of a conquest village on a game server
 *
 * @see fr.quatrevieux.araknemu.data.world.entity.conquest.ConquestVillage
 */
public final class ConquestVillageOwner {
    private final int serverId;
    private final int villageId;
    private final Alignment alignment;
    private final Instant captureDate;

    public ConquestVillageOwner(int serverId, int villageId, Alignment alignment, Instant captureDate) {
        this.serverId = serverId;
        this.villageId = villageId;
        this.alignment = alignment;
        this.captureDate = captureDate;
    }

    /**
     * The game server id
     */
    public int serverId() {
        return serverId;
    }

    /**
     * The village id
     *
     * @see fr.quatrevieux.araknemu.data.world.entity.conquest.ConquestVillage#id()
     */
    public int villageId() {
        return villageId;
    }

    /**
     * The alignment which owns the village
     * Can be bontarian, brakmarian or neutral
     */
    public Alignment alignment() {
        return alignment;
    }

    /**
     * The date when the village has been captured by its owner
     */
    public Instant captureDate() {
        return captureDate;
    }
}
