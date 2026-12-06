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

package fr.quatrevieux.araknemu.network.game.out.quest;

import org.checkerframework.checker.index.qual.NonNegative;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Detail of a quest step, for the quests book
 * The objectives are displayed by the client in the order of the map
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Quests.as
 */
public final class QuestStepDetail {
    private final int questId;
    private final int stepId;
    private final Map<Integer, Boolean> objectives;
    private final int[] steps;
    private final @NonNegative int index;

    /**
     * @param questId The quest
     * @param stepId The displayed step
     * @param objectives The objectives of the step, with their validation state
     * @param steps All the steps of the quest
     * @param index The index of the displayed step
     */
    public QuestStepDetail(int questId, int stepId, Map<Integer, Boolean> objectives, int[] steps, @NonNegative int index) {
        this.questId = questId;
        this.stepId = stepId;
        this.objectives = objectives;
        this.steps = steps;
        this.index = index;
    }

    @Override
    public String toString() {
        return "QS" + questId + "|" + stepId + "|" +
            objectives.entrySet().stream()
                .map(entry -> entry.getKey() + "," + (entry.getValue() ? 1 : 0))
                .collect(Collectors.joining(";")) + "|" +
            join(Arrays.copyOfRange(steps, 0, Math.min(index, steps.length))) + "|" +
            join(Arrays.copyOfRange(steps, Math.min(index + 1, steps.length), steps.length))
        ;
    }

    private static String join(int[] steps) {
        return Arrays.stream(steps).mapToObj(Integer::toString).collect(Collectors.joining(";"));
    }
}
