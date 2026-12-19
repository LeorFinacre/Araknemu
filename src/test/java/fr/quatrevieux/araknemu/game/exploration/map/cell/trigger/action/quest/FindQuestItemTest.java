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

import fr.quatrevieux.araknemu.data.world.entity.environment.InteractiveObjectTemplate;
import fr.quatrevieux.araknemu.data.world.entity.environment.MapTrigger;
import fr.quatrevieux.araknemu.data.world.entity.quest.Quest;
import fr.quatrevieux.araknemu.data.world.entity.quest.QuestObjective;
import fr.quatrevieux.araknemu.data.world.entity.quest.QuestStep;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.condition.ConditionParser;
import fr.quatrevieux.araknemu.game.condition.PlayerConditions;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.CellAction;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.ConditionalCellAction;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.house.chest.ChestService;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObject;
import fr.quatrevieux.araknemu.game.exploration.interactive.skill.OpenChest;
import fr.quatrevieux.araknemu.game.exploration.interactive.skill.PickUp;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.TriggerCell;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.quest.QuestService;
import fr.quatrevieux.araknemu.network.game.out.info.ItemInformation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FindQuestItemTest extends GameBaseCase {
    private ExplorationPlayer player;
    private FindQuestItem action;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushItemTemplates().pushHouses();
        dataSet.pushQuest(new Quest(7, new int[] {24}));
        dataSet.pushQuestStep(new QuestStep(24, new int[] {52}, 0, 0, new LinkedHashMap<>(), new int[0], new int[0], new int[0]));
        dataSet.pushQuestObjective(new QuestObjective(52, QuestObjective.BRING_ITEM, new String[] {"475", "39", "1"}));

        player = explorationPlayer();
        action = (FindQuestItem) new FindQuestItemFactory(container.get(ItemService.class)).create(new MapTrigger(7442, 240, FindQuestItem.ACTION_ID, "24,39", "-1"));
        requestStack.clear();
    }

    private int quantity() {
        return PlayerConditions.quantity(player.player(), 39);
    }

    @Test
    void onlyDuringTheStepAndOnce() {
        assertEquals(240, action.cell());

        final int initial = quantity();

        action.perform(player);
        assertEquals(initial, quantity());

        container.get(QuestService.class).start(player.player(), 7);
        action.perform(player);
        requestStack.assertLast(ItemInformation.obtained(1, 39));
        assertEquals(1, quantity());

        action.perform(player);
        assertEquals(1, quantity());
    }

    @Test
    void onlyForAGhostWithTriggerCondition() {
        final CellAction ghostAction = new ConditionalCellAction(action, container.get(ConditionParser.class).parse("Pf=1"));
        container.get(QuestService.class).start(player.player(), 7);
        requestStack.clear();

        // Alive : nothing
        ghostAction.perform(player);
        assertEquals(0, quantity());
        requestStack.assertEmpty();

        player.player().properties().energy().remove(10000);
        player.player().properties().energy().freeSoul();

        ghostAction.perform(player);
        assertEquals(1, quantity());
        requestStack.assertLast(ItemInformation.obtained(1, 39));
    }

    @Test
    void withQuantity() {
        action = (FindQuestItem) new FindQuestItemFactory(container.get(ItemService.class)).create(new MapTrigger(6161, 137, FindQuestItem.ACTION_ID, "24,39,10", "-1"));
        container.get(QuestService.class).start(player.player(), 7);

        action.perform(player);
        requestStack.assertLast(ItemInformation.obtained(10, 39));
        assertEquals(10, quantity());

        // Already in the inventory : nothing
        action.perform(player);
        assertEquals(10, quantity());
    }

    @Test
    void pickUpSkill() {
        container.get(QuestService.class).start(player.player(), 7);

        final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();

        try {
            final InteractiveObject pile = new InteractiveObject(
                new TriggerCell(137, action, player.map()),
                new InteractiveObjectTemplate(7510, "Tas de patates", new int[] {PickUp.SKILL_ID}, 0, 0, 0),
                executor
            );

            assertEquals(42, new PickUp().id());
            assertTrue(new PickUp().instant());
            assertTrue(new PickUp().start(player, pile));
            assertEquals(1, quantity());

            // Not a trigger cell : nothing
            final InteractiveObject other = new InteractiveObject(
                player.map().get(138),
                new InteractiveObjectTemplate(7510, "Tas de patates", new int[] {PickUp.SKILL_ID}, 0, 0, 0),
                executor
            );

            assertFalse(new PickUp().start(player, other));
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void finishedQuest() {
        container.get(QuestService.class).start(player.player(), 7);
        player.player().quests().get(7).entity().setFinished(true);

        action.perform(player);
        assertEquals(0, quantity());
    }

    @Test
    void openChestSkill() {
        container.get(QuestService.class).start(player.player(), 7);

        final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();

        try {
            final InteractiveObject chest = new InteractiveObject(
                new TriggerCell(200, action, player.map()),
                new InteractiveObjectTemplate(7350, "Coffre", new int[] {105, 104, 106}, 0, 0, 0),
                executor
            );

            assertTrue(new OpenChest(container.get(ChestService.class)).start(player, chest));
            assertEquals(1, quantity());
        } finally {
            executor.shutdownNow();
        }
    }
}
