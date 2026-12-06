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

package fr.quatrevieux.araknemu.data.world.entity.job;

import org.checkerframework.checker.index.qual.Positive;

/**
 * A skill of a job : harvest a resource, or craft an item
 * The ids correspond with the client `skills_xx.swf` file, into variable SK[id]
 */
public final class JobSkill {
    private final int id;
    private final int jobId;
    private final int harvestedItemId;
    private final @Positive int minLevel;

    /**
     * @param id The skill id
     * @param jobId The job id
     * @param harvestedItemId The harvested resource, or 0 for a craft skill
     * @param minLevel The minimal job level required to use the skill
     */
    public JobSkill(int id, int jobId, int harvestedItemId, @Positive int minLevel) {
        this.id = id;
        this.jobId = jobId;
        this.harvestedItemId = harvestedItemId;
        this.minLevel = minLevel;
    }

    public int id() {
        return id;
    }

    /**
     * The job id
     *
     * @see fr.quatrevieux.araknemu.data.constant.Job#id()
     */
    public int jobId() {
        return jobId;
    }

    /**
     * The item template id of the harvested resource, or 0 for a craft skill
     */
    public int harvestedItemId() {
        return harvestedItemId;
    }

    /**
     * Check if it's a harvest skill
     */
    public boolean harvest() {
        return harvestedItemId > 0;
    }

    /**
     * The minimal job level required to use the skill
     */
    public @Positive int minLevel() {
        return minLevel;
    }
}
