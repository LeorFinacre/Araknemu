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

package fr.quatrevieux.araknemu.game.handler.quest;

import fr.quatrevieux.araknemu.data.world.entity.quest.QuestObjective;
import fr.quatrevieux.araknemu.data.world.entity.quest.QuestStep;
import fr.quatrevieux.araknemu.game.handler.AbstractPlayingPacketHandler;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.quest.GameQuest;
import fr.quatrevieux.araknemu.game.quest.QuestService;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.quest.QuestStepRequest;
import fr.quatrevieux.araknemu.network.game.out.quest.QuestStepDetail;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Send the detail of a quest step
The step is relative to the current step of the quest : the 1.29 client always asks the current step
 */
public final class SendQuestStep extends AbstractPlayingPacketHandler<QuestStepRequest> {
    private final QuestService service;

    public SendQuestStep(QuestService service) {
        this.service = service;
    }

    @Override
    public void handle(GameSession session, GamePlayer player, QuestStepRequest packet) {
        final GameQuest quest = player.quests().get(packet.questId());

        if (quest == null) {
            return;
        }

        final int[] steps = quest.quest().steps();
        final int current = Math.max(quest.indexOf(quest.stepId()), 0);
        final int index = Math.max(0, Math.min(current + packet.delta(), steps.length - 1));

        if (index >= steps.length) {
            return;
        }
        final QuestStep step = service.step(steps[index]);

        if (step == null) {
            return;
        }

        final Map<Integer, Boolean> objectives = new LinkedHashMap<>();

        for (QuestObjective objective : service.objectives(player, step)) {
            // The previous steps are completed, and the next ones are not started
            objectives.put(objective.id(), index < current || (index == current && quest.validated(objective.id())));
        }

        session.send(new QuestStepDetail(quest.id(), step.id(), objectives, steps, index));
    }

    @Override
    public Class<QuestStepRequest> packet() {
        return QuestStepRequest.class;
    }
}
