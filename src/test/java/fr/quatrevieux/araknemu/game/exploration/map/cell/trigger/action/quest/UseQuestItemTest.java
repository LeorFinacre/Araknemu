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
import fr.quatrevieux.araknemu.network.game.out.info.ItemInformation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UseQuestItemTest extends GameBaseCase {
    private ExplorationPlayer player;
    private UseQuestItem action;
    private QuestService service;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushItemTemplates();
        dataSet.pushQuest(new Quest(7, new int[] {24}));
        dataSet.pushQuestStep(new QuestStep(24, new int[] {52, 53}, 0, 0, new LinkedHashMap<>(), new int[0], new int[0], new int[0]));
        dataSet.pushQuestObjective(new QuestObjective(52, QuestObjective.FREE, new String[0]));
        dataSet.pushQuestObjective(new QuestObjective(53, QuestObjective.FREE, new String[0]));

        player = explorationPlayer();
        service = container.get(QuestService.class);
        action = (UseQuestItem) new UseQuestItemFactory(service).create(new MapTrigger(6260, 164, UseQuestItem.ACTION_ID, "52,39", "-1"));
        requestStack.clear();
    }

    private int quantity() {
        return PlayerConditions.quantity(player.player(), 39);
    }

    @Test
    void clickable() {
        assertTrue(action instanceof ClickableCellAction);
        assertEquals(164, action.cell());
    }

    @Test
    void withoutItemShouldDoNothing() {
        service.start(player.player(), 7);
        requestStack.clear();

        action.perform(player);

        assertTrue(service.canComplete(player.player(), 52));
        requestStack.assertEmpty();
    }

    @Test
    void withoutQuestShouldKeepTheItem() throws Exception {
        player.inventory().add(container.get(ItemService.class).create(39), 2, -1);
        requestStack.clear();

        action.perform(player);

        assertEquals(2, quantity());
        requestStack.assertEmpty();
    }

    @Test
    void useTheItem() throws Exception {
        player.inventory().add(container.get(ItemService.class).create(39), 2, -1);
        service.start(player.player(), 7);
        requestStack.clear();

        action.perform(player);

        assertEquals(1, quantity());
        assertFalse(service.canComplete(player.player(), 52));
        assertTrue(service.canComplete(player.player(), 53));
        requestStack.assertOne(ItemInformation.lost(1, 39));

        // Already validated : the item is kept
        action.perform(player);
        assertEquals(1, quantity());
    }
}
