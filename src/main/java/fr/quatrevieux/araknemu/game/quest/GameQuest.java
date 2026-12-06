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

package fr.quatrevieux.araknemu.game.quest;

import fr.quatrevieux.araknemu.data.living.entity.player.PlayerQuest;
import fr.quatrevieux.araknemu.data.world.entity.quest.Quest;

import java.time.Instant;
import java.util.Arrays;
import java.util.stream.IntStream;

/**
 * A quest started by a player
 */
public final class GameQuest {
    private final Quest quest;
    private final PlayerQuest entity;

    public GameQuest(Quest quest, PlayerQuest entity) {
        this.quest = quest;
        this.entity = entity;
    }

    public int id() {
        return quest.id();
    }

    public Quest quest() {
        return quest;
    }

    public PlayerQuest entity() {
        return entity;
    }

    /**
     * The current step id (the last step when the quest is finished)
     */
    public int stepId() {
        return entity.stepId();
    }

    public boolean finished() {
        return entity.finished();
    }

    /**
     * Check if the finished quest can be started again (repeatable quest, after its delay)
     * A quest finished before the storage of the finish date can be started again immediately
     */
    public boolean restartable() {
        final int delay = quest.repeatDelay();
        final Instant finishedAt = entity.finishedAt();

        if (!entity.finished() || delay < 0) {
            return false;
        }

        return finishedAt == null || !finishedAt.plusSeconds(delay).isAfter(Instant.now());
    }

    /**
     * Get the position of a step in the quest
     *
     * @return The step index, or -1 if the step is not part of the quest
     */
    public int indexOf(int stepId) {
        final int[] steps = quest.steps();

        for (int i = 0; i < steps.length; ++i) {
            if (steps[i] == stepId) {
                return i;
            }
        }

        return -1;
    }

    /**
     * Check if the objective of the current step is validated
     * All the objectives are validated when the quest is finished
     */
    public boolean validated(int objectiveId) {
        if (entity.finished()) {
            return true;
        }

        for (int validated : entity.validatedObjectives()) {
            if (validated == objectiveId) {
                return true;
            }
        }

        return false;
    }

    /**
     * Mark an objective of the current step as validated
     */
    void validate(int objectiveId) {
        if (validated(objectiveId)) {
            return;
        }

        entity.setValidatedObjectives(
            IntStream.concat(Arrays.stream(entity.validatedObjectives()), IntStream.of(objectiveId)).toArray()
        );
    }

    /**
     * Go to the next step, or finish the quest if the current step is the last one
     *
     * @return true if the quest is finished
     */
    boolean next() {
        final int[] steps = quest.steps();
        final int index = indexOf(entity.stepId());

        entity.setValidatedObjectives(new int[0]);

        if (index < 0 || index + 1 >= steps.length) {
            entity.setFinished(true);
            entity.setFinishedAt(Instant.now());
            return true;
        }

        entity.setStepId(steps[index + 1]);

        return false;
    }
}
