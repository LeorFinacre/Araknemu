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

import fr.quatrevieux.araknemu.data.world.entity.quest.Quest;
import fr.quatrevieux.araknemu.data.world.entity.quest.QuestObjective;
import fr.quatrevieux.araknemu.data.world.entity.quest.QuestStep;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.quest.QuestService;
import fr.quatrevieux.araknemu.network.game.in.quest.QuestListRequest;
import fr.quatrevieux.araknemu.network.game.in.quest.QuestStepRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

class QuestHandlersTest extends GameBaseCase {
    private QuestService service;
    private GamePlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushItemTemplates();
        pushQuests();

        service = container.get(QuestService.class);
        player = gamePlayer(true);
        requestStack.clear();
    }

    @Test
    void list() throws Exception {
        new SendQuestList().handle(session, new QuestListRequest());
        requestStack.assertLast("QL");

        service.start(player, 3);
        new SendQuestList().handle(session, new QuestListRequest());
        requestStack.assertLast("QL|3;0;1");
    }

    @Test
    void stepNotStarted() throws Exception {
        new SendQuestStep(service).handle(session, new QuestStepRequest(3, 0));

        requestStack.assertEmpty();
    }

    @Test
    void currentStep() throws Exception {
        service.start(player, 3);
        service.validate(player, 100);
        requestStack.clear();

        new SendQuestStep(service).handle(session, new QuestStepRequest(3, 0));
        requestStack.assertLast("QS3|10|100,1;101,0||11");
    }

    @Test
    void otherSteps() throws Exception {
        service.start(player, 3);
        service.validate(player, 100);
        service.validate(player, 101);
        requestStack.clear();

        new SendQuestStep(service).handle(session, new QuestStepRequest(3, -1));
        requestStack.assertLast("QS3|10|100,1;101,1||11");

        new SendQuestStep(service).handle(session, new QuestStepRequest(3, 0));
        requestStack.assertLast("QS3|11|102,0|10|");

        new SendQuestStep(service).handle(session, new QuestStepRequest(3, 5));
        requestStack.assertLast("QS3|11|102,0|10|");
    }

    @Test
    void finishedQuest() throws Exception {
        service.start(player, 3);
        service.validate(player, 100);
        service.validate(player, 101);
        service.validate(player, 102);
        requestStack.clear();

        new SendQuestStep(service).handle(session, new QuestStepRequest(3, 0));
        requestStack.assertLast("QS3|11|102,1|10|");
    }

    private void pushQuests() throws Exception {
        Map<Integer, Integer> items = new LinkedHashMap<>();
        items.put(284, 2);

        dataSet.pushQuest(new Quest(3, new int[] {10, 11}));
        dataSet.pushQuestStep(new QuestStep(10, new int[] {100, 101}, 1000, 50, items, new int[] {3}, new int[0], new int[0]));
        dataSet.pushQuestStep(new QuestStep(11, new int[] {102}, 0, 0, new LinkedHashMap<>(), new int[0], new int[0], new int[0]));
        dataSet.pushQuestObjective(new QuestObjective(100, QuestObjective.TALK, new String[] {"472"}));
        dataSet.pushQuestObjective(new QuestObjective(101, QuestObjective.BRING_ITEM, new String[] {"472", "284", "3"}));
        dataSet.pushQuestObjective(new QuestObjective(102, QuestObjective.TALK_AGAIN, new String[] {"472"}));
    }
}
