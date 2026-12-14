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

package fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.quest;

import fr.quatrevieux.araknemu.data.world.entity.environment.npc.ResponseAction;
import fr.quatrevieux.araknemu.data.world.entity.quest.Quest;
import fr.quatrevieux.araknemu.data.world.entity.quest.QuestObjective;
import fr.quatrevieux.araknemu.data.world.entity.quest.QuestStep;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.Action;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.game.quest.QuestService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QuestActionsTest extends GameBaseCase {
    private QuestService service;
    private ExplorationPlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushItemTemplates();
        pushQuests();

        service = container.get(QuestService.class);
        player = explorationPlayer();
        requestStack.clear();
    }

    @Test
    void startQuest() {
        StartQuest.Factory factory = new StartQuest.Factory(service);
        Action action = factory.create(new ResponseAction(1, "START_QUEST", "3"));

        assertEquals("START_QUEST", factory.type());
        assertInstanceOf(StartQuest.class, action);
        assertFalse(factory.create(new ResponseAction(1, "START_QUEST", "404")).check(player));
        assertTrue(action.check(player));

        action.apply(player);

        assertTrue(player.player().quests().has(3));
        assertFalse(action.check(player));
    }

    @Test
    void startQuestOngoing() {
        StartQuest action = (StartQuest) new StartQuest.Factory(service).create(new ResponseAction(1, "START_QUEST", "3, ongoing"));

        assertTrue(action.check(player));
        assertTrue(action.startable(player));
        action.apply(player);
        assertTrue(player.player().quests().has(3));

        // Available again while the quest is not finished, without starting it again
        assertTrue(action.check(player));
        assertFalse(action.startable(player));
        action.apply(player);

        player.player().quests().get(3).entity().setFinished(true);
        assertFalse(action.check(player));
    }

    @Test
    void startQuestCheckOnly() {
        StartQuest action = (StartQuest) new StartQuest.Factory(service).create(new ResponseAction(1, "START_QUEST", "3,ongoing,check"));

        assertTrue(action.check(player));
        assertTrue(action.startable(player));
        action.apply(player);
        assertFalse(player.player().quests().has(3));

        service.start(player.player(), 3);
        assertTrue(action.check(player));

        player.player().quests().get(3).entity().setFinished(true);
        assertFalse(action.check(player));
    }

    @Test
    void validateTalkObjective() {
        ValidateQuestObjective.Factory factory = new ValidateQuestObjective.Factory(service);
        Action action = factory.create(new ResponseAction(1, "QUEST_OBJ", "100"));

        assertEquals("QUEST_OBJ", factory.type());
        assertFalse(action.check(player));

        service.start(player.player(), 3);
        assertTrue(action.check(player));

        action.apply(player);

        assertTrue(player.player().quests().get(3).validated(100));
        assertFalse(action.check(player));
    }

    @Test
    void validateBringObjective() {
        Action action = new ValidateQuestObjective(service, 101);

        service.start(player.player(), 3);
        assertFalse(action.check(player));

        player.player().inventory().add(container.get(ItemService.class).create(284), 2);
        assertFalse(action.check(player));

        player.player().inventory().add(container.get(ItemService.class).create(284), 3);
        assertTrue(action.check(player));

        action.apply(player);

        assertTrue(player.player().quests().get(3).validated(101));
        assertEquals(2, salt());
    }

    @Test
    void validateSeveralObjectives() {
        Action action = new ValidateQuestObjective.Factory(service).create(new ResponseAction(1, "QUEST_OBJ", "100, 101"));

        service.start(player.player(), 3);
        assertFalse(action.check(player));

        player.player().inventory().add(container.get(ItemService.class).create(284), 3);
        assertTrue(action.check(player));

        action.apply(player);

        assertEquals(11, player.player().quests().get(3).stepId());
        assertEquals(2, salt());
        assertFalse(action.check(player));
    }

    @Test
    void validateSeveralObjectivesShouldNotBeAvailableIfOneIsAlreadyValidated() {
        Action action = new ValidateQuestObjective(service, 100, 101);

        service.start(player.player(), 3);
        player.player().inventory().add(container.get(ItemService.class).create(284), 3);
        service.validate(player.player(), 100);

        assertFalse(action.check(player));
    }

    @Test
    void applyWithoutItemsShouldDoNothing() {
        service.start(player.player(), 3);
        new ValidateQuestObjective(service, 101).apply(player);

        assertFalse(player.player().quests().get(3).validated(101));
    }

    private int salt() {
        int quantity = 0;

        for (InventoryEntry entry : player.player().inventory()) {
            if (entry.templateId() == 284) {
                quantity += entry.quantity();
            }
        }

        return quantity;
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
