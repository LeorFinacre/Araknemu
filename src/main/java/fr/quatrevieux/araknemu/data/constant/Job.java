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

package fr.quatrevieux.araknemu.data.constant;

import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * List of the jobs
 * The ids correspond with the client `jobs_xx.swf` file, into variable J[id]
 *
 * A job is a base job (harvest or craft), or a specialization (smithmagic) of a base job
 */
public enum Job {
    LUMBERJACK(2),
    SWORD_SMITH(11),
    BOW_CARVER(13),
    HAMMER_SMITH(14),
    SHOEMAKER(15),
    JEWELLER(16),
    DAGGER_SMITH(17),
    STAFF_CARVER(18),
    WAND_CARVER(19),
    SHOVEL_SMITH(20),
    MINER(24),
    BAKER(25),
    ALCHEMIST(26),
    TAILOR(27),
    FARMER(28),
    AXE_SMITH(31),
    FISHERMAN(36),
    HUNTER(41),
    DAGGER_SMITHMAGUS(43, DAGGER_SMITH),
    SWORD_SMITHMAGUS(44, SWORD_SMITH),
    HAMMER_SMITHMAGUS(45, HAMMER_SMITH),
    SHOVEL_SMITHMAGUS(46, SHOVEL_SMITH),
    AXE_SMITHMAGUS(47, AXE_SMITH),
    BOW_CARVMAGUS(48, BOW_CARVER),
    WAND_CARVMAGUS(49, WAND_CARVER),
    STAFF_CARVMAGUS(50, STAFF_CARVER),
    BUTCHER(56),
    FISHMONGER(58),
    SHIELD_SMITH(60),
    SHOEMAGUS(62, SHOEMAKER),
    JEWELMAGUS(63, JEWELLER),
    COSTUMAGUS(64, TAILOR),
    HANDYMAN(65),
    ;

    private final int id;
    private final @Nullable Job parent;

    Job(int id) {
        this(id, null);
    }

    Job(int id, @Nullable Job parent) {
        this.id = id;
        this.parent = parent;
    }

    /**
     * The job id
     */
    public int id() {
        return id;
    }

    /**
     * The base job of the specialization, or null for a base job
     */
    public @Nullable Job parent() {
        return parent;
    }

    /**
     * Check if the job is a specialization (smithmagic) of a base job
     */
    public boolean specialization() {
        return parent != null;
    }

    /**
     * Get a job by its id
     *
     * @param id The job id
     *
     * @return The job, or null if not found
     */
    public static @Nullable Job byId(int id) {
        for (Job job : values()) {
            if (job.id == id) {
                return job;
            }
        }

        return null;
    }
}
