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

import org.checkerframework.checker.nullness.qual.Nullable;

import java.time.Instant;

/**
 * A quest started by a player
 */
public final class PlayerQuest {
    private final int playerId;
    private final int questId;
    private int stepId;
    private boolean finished;
    private int[] validatedObjectives;
    private @Nullable Instant finishedAt;

    public PlayerQuest(int playerId, int questId, int stepId, boolean finished, int[] validatedObjectives) {
        this(playerId, questId, stepId, finished, validatedObjectives, null);
    }

    public PlayerQuest(int playerId, int questId, int stepId, boolean finished, int[] validatedObjectives, @Nullable Instant finishedAt) {
        this.playerId = playerId;
        this.questId = questId;
        this.stepId = stepId;
        this.finished = finished;
        this.validatedObjectives = validatedObjectives;
        this.finishedAt = finishedAt;
    }

    public PlayerQuest(int playerId, int questId, int stepId) {
        this(playerId, questId, stepId, false, new int[0]);
    }

    public int playerId() {
        return playerId;
    }

    public int questId() {
        return questId;
    }

    /**
     * The current step of the quest (the last one when the quest is finished)
     */
    public int stepId() {
        return stepId;
    }

    public void setStepId(int stepId) {
        this.stepId = stepId;
    }

    public boolean finished() {
        return finished;
    }

    public void setFinished(boolean finished) {
        this.finished = finished;
    }

    /**
     * The validated objectives of the current step
     */
    public int[] validatedObjectives() {
        return validatedObjectives;
    }

    public void setValidatedObjectives(int[] validatedObjectives) {
        this.validatedObjectives = validatedObjectives;
    }

    /**
     * The date when the quest has been finished, or null if not finished (or finished before this date was stored)
     */
    public @Nullable Instant finishedAt() {
        return finishedAt;
    }

    public void setFinishedAt(@Nullable Instant finishedAt) {
        this.finishedAt = finishedAt;
    }
}
