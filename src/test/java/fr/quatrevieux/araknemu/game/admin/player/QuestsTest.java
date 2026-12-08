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

package fr.quatrevieux.araknemu.game.admin.player;

import fr.quatrevieux.araknemu.data.world.entity.quest.Quest;
import fr.quatrevieux.araknemu.data.world.entity.quest.QuestObjective;
import fr.quatrevieux.araknemu.data.world.entity.quest.QuestStep;
import fr.quatrevieux.araknemu.game.admin.CommandTestCase;
import fr.quatrevieux.araknemu.game.quest.QuestService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QuestsTest extends CommandTestCase {
    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushItemTemplates();
        pushQuests();

        command = new Quests(gamePlayer(true), container.get(QuestService.class));
    }

    @Test
    void listWithoutQuests() throws Exception {
        execute("quest");

        assertInfo("The player has no quest");
    }

    @Test
    void startAndList() throws Exception {
        execute("quest", "start", "3");
        assertSuccess("The quest 3 is started");

        execute("quest", "validate", "100");
        assertSuccess("The objective 100 is validated");

        performer.logs.clear();
        execute("quest", "list");
        assertInfo("Quest 3 : step 10, objectives 100 (validated), 101");
    }

    @Test
    void errors() throws Exception {
        execute("quest", "start", "404");
        assertError("The quest 404 does not exist");

        execute("quest", "validate", "100");
        assertError("The objective 100 is not part of the current step of a quest, or is already validated");

        execute("quest", "step", "3");
        assertError("The quest 3 is not in progress");

        execute("quest", "forget", "3");
        assertError("The quest 3 is not started");

        execute("quest", "foo");
        assertError("Invalid action foo");
    }

    @Test
    void stepUntilFinished() throws Exception {
        execute("quest", "start", "3");
        execute("quest", "step", "3");
        assertSuccess("The step 10 of the quest 3 is completed");
        assertEquals(11, gamePlayer().quests().get(3).stepId());

        execute("quest", "step", "3");
        assertTrue(gamePlayer().quests().get(3).finished());

        performer.logs.clear();
        execute("quest");
        assertInfo("Quest 3 : finished");
    }

    @Test
    void forget() throws Exception {
        execute("quest", "start", "3");
        execute("quest", "forget", "3");

        assertSuccess("The quest 3 is removed");
        assertFalse(gamePlayer().quests().has(3));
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
