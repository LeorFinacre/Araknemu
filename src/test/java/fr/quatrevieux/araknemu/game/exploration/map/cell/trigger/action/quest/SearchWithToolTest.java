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
import fr.quatrevieux.araknemu.game.condition.PlayerConditions;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.ClickableCellAction;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.quest.QuestService;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import fr.quatrevieux.araknemu.network.game.out.info.ItemInformation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SearchWithToolTest extends GameBaseCase {
    private ExplorationPlayer player;
    private SearchWithTool action;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushItemTemplates();
        dataSet.pushQuest(new Quest(7, new int[] {24}));
        dataSet.pushQuestStep(new QuestStep(24, new int[] {52}, 0, 0, new LinkedHashMap<>(), new int[0], new int[0], new int[0]));
        dataSet.pushQuestObjective(new QuestObjective(52, QuestObjective.BRING_ITEM, new String[] {"475", "39", "1"}));

        player = explorationPlayer();
        action = (SearchWithTool) new SearchWithToolFactory(container.get(ItemService.class)).create(new MapTrigger(1940, 284, SearchWithTool.ACTION_ID, "24,39,40", "-1"));
        requestStack.clear();
    }

    private int quantity() {
        return PlayerConditions.quantity(player.player(), 39);
    }

    @Test
    void clickable() {
        assertTrue(action instanceof ClickableCellAction);
        assertEquals(284, action.cell());
    }

    @Test
    void withoutToolShouldSendError() {
        container.get(QuestService.class).start(player.player(), 7);
        requestStack.clear();

        action.perform(player);
        requestStack.assertLast(new Error(SearchWithTool.MISSING_ITEM_ERROR));
        assertEquals(0, quantity());

        // In the inventory, but not equipped
        player.inventory().add(container.get(ItemService.class).create(40));
        requestStack.clear();

        action.perform(player);
        requestStack.assertLast(new Error(SearchWithTool.MISSING_ITEM_ERROR));
        assertEquals(0, quantity());
    }

    @Test
    void withToolWithoutQuestShouldDoNothing() throws Exception {
        player.inventory().add(container.get(ItemService.class).create(40), 1, 1);
        requestStack.clear();

        action.perform(player);
        requestStack.assertEmpty();
        assertEquals(0, quantity());
    }

    @Test
    void withToolDuringTheStep() throws Exception {
        player.inventory().add(container.get(ItemService.class).create(40), 1, 1);
        container.get(QuestService.class).start(player.player(), 7);
        requestStack.clear();

        action.perform(player);
        requestStack.assertLast(ItemInformation.obtained(1, 39));
        assertEquals(1, quantity());

        action.perform(player);
        assertEquals(1, quantity());
    }
}
