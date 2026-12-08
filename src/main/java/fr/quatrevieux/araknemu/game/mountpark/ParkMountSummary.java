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

package fr.quatrevieux.araknemu.game.mountpark;

/**
 * Summary of a mount stored into a mount park, displayed on the guild panel
 */
public final class ParkMountSummary {
    private final int modelId;
    private final String name;
    private final int ownerId;
    private final String ownerName;

    public ParkMountSummary(int modelId, String name, int ownerId, String ownerName) {
        this.modelId = modelId;
        this.name = name;
        this.ownerId = ownerId;
        this.ownerName = ownerName;
    }

    /**
     * The mount model id
     */
    public int modelId() {
        return modelId;
    }

    /**
     * The mount name, or an empty string if the mount has no name
     */
    public String name() {
        return name;
    }

    /**
     * The owner player id
     */
    public int ownerId() {
        return ownerId;
    }

    /**
     * The owner player name
     */
    public String ownerName() {
        return ownerName;
    }
}
