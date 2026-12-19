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

package fr.quatrevieux.araknemu.data.world.repository.implementation.sql;

import fr.quatrevieux.araknemu.core.dbal.executor.ConnectionPoolExecutor;
import fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException;
import fr.quatrevieux.araknemu.data.world.entity.quest.Quest;
import fr.quatrevieux.araknemu.data.world.entity.quest.QuestObjective;
import fr.quatrevieux.araknemu.data.world.entity.quest.QuestStep;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqlQuestRepositoriesTest extends GameBaseCase {
    private SqlQuestRepository quests;
    private SqlQuestStepRepository steps;
    private SqlQuestObjectiveRepository objectives;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        pushQuests();

        ConnectionPoolExecutor executor = new ConnectionPoolExecutor(app.database().get("game"));

        quests = new SqlQuestRepository(executor);
        steps = new SqlQuestStepRepository(executor);
        objectives = new SqlQuestObjectiveRepository(executor);
    }

    @Test
    void quest() throws Exception {
        Quest quest = quests.get(new Quest(3, new int[0]));

        assertEquals(3, quest.id());
        assertArrayEquals(new int[] {10, 11}, quest.steps());
        assertEquals(-1, quest.repeatDelay());
        assertEquals(0, quest.alignmentLevel());
        assertEquals(82800, dataSet.pushQuest(new Quest(4, new int[] {12}, 82800)).repeatDelay());
        assertEquals(82800, quests.get(new Quest(4, new int[0])).repeatDelay());
        assertTrue(quests.has(new Quest(3, new int[0])));
        assertFalse(quests.has(new Quest(5, new int[0])));
        assertThrows(EntityNotFoundException.class, () -> quests.get(new Quest(5, new int[0])));
        assertEquals(2, quests.all().size());

        dataSet.pushQuest(new Quest(5, new int[] {13}, -1, 1));
        assertEquals(1, quests.get(new Quest(5, new int[0])).alignmentLevel());
    }

    @Test
    void step() {
        QuestStep step = steps.get(new QuestStep(10, new int[0], 0, 0, Collections.emptyMap(), new int[0], new int[0], new int[0]));

        assertEquals(10, step.id());
        assertArrayEquals(new int[] {100, 101}, step.objectives());
        assertEquals(1000, step.experience());
        assertEquals(50, step.kamas());
        assertEquals(Collections.singletonMap(284, 2), step.items());
        assertArrayEquals(new int[] {3}, step.emotes());
        assertArrayEquals(new int[0], step.jobs());
        assertArrayEquals(new int[0], step.spells());
        assertEquals(2, steps.all().size());
    }

    @Test
    void objective() {
        QuestObjective objective = objectives.get(new QuestObjective(101, 0, new String[0]));

        assertEquals(101, objective.id());
        assertEquals(QuestObjective.BRING_ITEM, objective.type());
        assertArrayEquals(new String[] {"472", "284", "3"}, objective.parameters());
        assertTrue(objectives.has(new QuestObjective(100, 0, new String[0])));
        assertEquals(3, objectives.all().size());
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
