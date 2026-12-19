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

package fr.quatrevieux.araknemu.data.world.entity.quest;

import org.checkerframework.checker.index.qual.NonNegative;

/**
 * A quest, made of ordered steps
 * The quest names are stored in the client lang files
 */
public final class Quest {
    private final int id;
    private final int[] steps;
    private final int repeatDelay;
    private final @NonNegative int alignmentLevel;

    public Quest(int id, int[] steps) {
        this(id, steps, -1);
    }

    /**
     * @param repeatDelay Delay in seconds before the quest can be started again once finished, or -1 if the quest cannot be repeated
     */
    public Quest(int id, int[] steps, int repeatDelay) {
        this(id, steps, repeatDelay, 0);
    }

    /**
     * @param repeatDelay Delay in seconds before the quest can be started again once finished, or -1 if the quest cannot be repeated
     * @param alignmentLevel Alignment levels given to the player when the quest is finished (alignment quests), or 0
     */
    public Quest(int id, int[] steps, int repeatDelay, @NonNegative int alignmentLevel) {
        this.id = id;
        this.steps = steps;
        this.alignmentLevel = alignmentLevel;
        this.repeatDelay = repeatDelay;
    }

    public int id() {
        return id;
    }

    /**
     * The quest steps ids, in the order of completion
     */
    public int[] steps() {
        return steps;
    }

    /**
     * Delay in seconds before the quest can be started again once finished (like the daily dopeul quests)
     *
     * @return The delay, or -1 if the quest cannot be repeated
     */
    public int repeatDelay() {
        return repeatDelay;
    }

    /**
     * Alignment levels given to the player when the quest is finished
     * Each alignment quest of Bonta and Brâkmar gives one level, up to the level 100
     *
     * @return The number of levels, or 0 if the quest is not an alignment quest
     */
    public @NonNegative int alignmentLevel() {
        return alignmentLevel;
    }
}
