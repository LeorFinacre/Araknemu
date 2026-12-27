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

package fr.quatrevieux.araknemu.data.world.entity.conquest;

import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.value.Position;

import java.time.Duration;

/**
 * Conquest village
 * Owning a village gives access to it, and allows the alignment to capture 17 more subareas
 *
 * The village is identified by the subarea of its prism room, like the client does (CW packet)
 */
public final class ConquestVillage {
    private final int id;
    private final int[] subAreas;
    private final Position prismPosition;
    private final Alignment defaultAlignment;
    private final int[] restrictedSubAreas;
    private final int gateMap;
    private final Duration doorDuration;

    /**
     * @param id The village id, which is the id of the subarea of its prism room
     * @param subAreas The subareas of the village
     * @param prismPosition The position of the heart prism of the village
     * @param defaultAlignment The owner of the village on the first start of the server
     * @param restrictedSubAreas The subareas reserved to the owner while the gate is closed. The prism room is always reserved.
     * @param gateMap The map of the gate, where the guards are fought to open it. -1 if the gate cannot be opened.
     * @param doorDuration Opening duration of the gate. The prism room is opened half of this duration.
     */
    public ConquestVillage(int id, int[] subAreas, Position prismPosition, Alignment defaultAlignment, int[] restrictedSubAreas, int gateMap, Duration doorDuration) {
        this.id = id;
        this.subAreas = subAreas;
        this.prismPosition = prismPosition;
        this.defaultAlignment = defaultAlignment;
        this.restrictedSubAreas = restrictedSubAreas;
        this.gateMap = gateMap;
        this.doorDuration = doorDuration;
    }

    public ConquestVillage(int id, int[] subAreas, Position prismPosition, Alignment defaultAlignment) {
        this(id, subAreas, prismPosition, defaultAlignment, subAreas, -1, Duration.ofMinutes(20));
    }

    /**
     * The village id
     * It's the id of the subarea of the prism room
     */
    public int id() {
        return id;
    }

    /**
     * All the subareas of the village, including the prism room
     * These subareas take the alignment of the owner of the village
     */
    public int[] subAreas() {
        return subAreas;
    }

    /**
     * The position of the prism (heart) of the village, into the prism room
     */
    public Position prismPosition() {
        return prismPosition;
    }

    /**
     * The owner of the village when the game server starts the first time
     * Can be bontarian, brakmarian or neutral
     */
    public Alignment defaultAlignment() {
        return defaultAlignment;
    }

    /**
     * The subareas reserved to the owner while the gate is closed
     * The gate and the border of the village are not reserved : the attackers must reach the guards
     */
    public int[] restrictedSubAreas() {
        return restrictedSubAreas;
    }

    /**
     * The map of the gate of the village : winning a fight against the guards of this map opens the gate
     * -1 if the gate cannot be opened by a fight
     */
    public int gateMap() {
        return gateMap;
    }

    /**
     * Opening duration of the gate of the village
     * The prism room is opened just after, for half of this duration
     */
    public Duration doorDuration() {
        return doorDuration;
    }
}
