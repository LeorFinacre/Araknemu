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
    private final int playerId;
    private final int jobId;
    private @NonNegative long experience;

    public PlayerJob(int playerId, int jobId, @NonNegative long experience) {
        this.playerId = playerId;
        this.jobId = jobId;
        this.experience = experience;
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
}
