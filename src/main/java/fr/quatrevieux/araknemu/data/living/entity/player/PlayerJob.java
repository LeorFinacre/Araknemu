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

package fr.quatrevieux.araknemu.data.living.entity.player;

import org.checkerframework.checker.index.qual.NonNegative;

/**
 * A job learned by a player
 */
public final class PlayerJob {
    public static final int DEFAULT_MIN_SLOTS = 2;

    private final int playerId;
    private final int jobId;
    private @NonNegative long experience;
    private int options;
    private int minSlots;

    /**
     * @param playerId The player
     * @param jobId The job
     * @param experience The job experience
     * @param options The crafter options, as bit flags (see the craftsmen book)
     * @param minSlots The minimum number of ingredients of the recipes made for the other players
     */
    public PlayerJob(int playerId, int jobId, @NonNegative long experience, int options, int minSlots) {
        this.playerId = playerId;
        this.jobId = jobId;
        this.experience = experience;
        this.options = options;
        this.minSlots = minSlots;
    }

    public PlayerJob(int playerId, int jobId, @NonNegative long experience) {
        this(playerId, jobId, experience, 0, DEFAULT_MIN_SLOTS);
    }

    public PlayerJob(int playerId, int jobId) {
        this(playerId, jobId, 0);
    }

    public int playerId() {
        return playerId;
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
     * The job experience
     */
    public @NonNegative long experience() {
        return experience;
    }

    public void setExperience(@NonNegative long experience) {
        this.experience = experience;
    }

    public int options() {
        return options;
    }

    public void setOptions(int options) {
        this.options = options;
    }

    public int minSlots() {
        return minSlots;
    }

    public void setMinSlots(int minSlots) {
        this.minSlots = minSlots;
    }
}
