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

import fr.quatrevieux.araknemu.game.condition.ConditionParser;
import fr.quatrevieux.araknemu.game.condition.PlayerCondition;
import fr.quatrevieux.araknemu.game.player.GamePlayer;

import java.util.function.BiPredicate;

/**
 * The conditions on the quests of a player
 *
 * - QA : the quest is available (never started), like "QA=173"
 * - QO : the quest is ongoing (started and not finished), like "QO=173"
 * - QF : the quest is finished, like "QF=173"
 * - QT : the current step of an ongoing quest, like "QT=346"
 * - QV : the objective of the current step of an ongoing quest is validated, like "QV=745"
 * - QJ : the objective has just been validated by talking to the current npc, like "QJ=751"
 *
 * Use the "!" operator to negate the condition, like "QA!173" for a quest already started
 */
public final class QuestConditions {
    private QuestConditions() {
    }

    /**
     * Register the conditions into the parser
     */
    public static ConditionParser register(ConditionParser parser) {
        return parser
            .register("QA", condition((player, id) -> player.quests().canStart(id)))
            .register("QO", condition((player, id) -> {
                final GameQuest quest = player.quests().get(id);

                return quest != null && !quest.finished();
            }))
            .register("QF", condition((player, id) -> {
                final GameQuest quest = player.quests().get(id);

                return quest != null && quest.finished();
            }))
            .register("QT", condition((player, id) -> player.quests().all().stream().anyMatch(quest -> !quest.finished() && quest.stepId() == id)))
            .register("QV", condition((player, id) -> player.quests().all().stream().anyMatch(quest -> !quest.finished() && quest.validated(id))))
            .register("QJ", condition((player, id) -> player.quests().validatedOnTalk(id)))
        ;
    }

    private static ConditionParser.Factory condition(BiPredicate<GamePlayer, Integer> predicate) {
        return (operator, value) -> {
            final int id = Integer.parseInt(value);

            // Check the operator
            ConditionParser.is(operator, true);

            return (PlayerCondition) player -> ConditionParser.is(operator, predicate.test(player, id));
        };
    }
}
