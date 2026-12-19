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

package fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.quest;

import fr.quatrevieux.araknemu.data.world.entity.environment.MapTrigger;
import fr.quatrevieux.araknemu.data.world.entity.quest.Quest;
import fr.quatrevieux.araknemu.data.world.entity.quest.QuestObjective;
import fr.quatrevieux.araknemu.data.world.entity.quest.QuestStep;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.quest.QuestService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValidateQuestObjectiveOnCellTest extends GameBaseCase {
    private ExplorationPlayer player;
    private ValidateQuestObjectiveOnCell action;
    private QuestService service;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushQuest(new Quest(7, new int[] {24}));
        dataSet.pushQuestStep(new QuestStep(24, new int[] {52, 53}, 0, 0, new LinkedHashMap<>(), new int[0], new int[0], new int[0]));
        dataSet.pushQuestObjective(new QuestObjective(52, QuestObjective.FREE, new String[0]));
        dataSet.pushQuestObjective(new QuestObjective(53, QuestObjective.FREE, new String[0]));

        player = explorationPlayer();
        service = container.get(QuestService.class);
        action = (ValidateQuestObjectiveOnCell) new ValidateQuestObjectiveOnCellFactory(service).create(new MapTrigger(4602, 658, ValidateQuestObjectiveOnCell.ACTION_ID, "52", "-1"));
    }

    @Test
    void cell() {
        assertEquals(658, action.cell());
    }

    @Test
    void notStartedQuest() {
        action.perform(player);

        assertFalse(player.player().quests().has(7));
    }

    @Test
    void validateTheObjective() {
        service.start(player.player(), 7);

        assertTrue(service.canComplete(player.player(), 52));

        action.perform(player);

        assertFalse(service.canComplete(player.player(), 52));
        assertTrue(service.canComplete(player.player(), 53));

        // Already validated : nothing is done
        action.perform(player);
        assertFalse(service.canComplete(player.player(), 52));
    }
}
