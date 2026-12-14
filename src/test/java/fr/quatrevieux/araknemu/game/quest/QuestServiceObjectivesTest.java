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

import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.data.world.entity.environment.npc.ResponseAction;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate;
import fr.quatrevieux.araknemu.data.world.entity.quest.Quest;
import fr.quatrevieux.araknemu.data.world.entity.quest.QuestObjective;
import fr.quatrevieux.araknemu.data.world.entity.quest.QuestStep;
import fr.quatrevieux.araknemu.game.condition.PlayerConditions;
import fr.quatrevieux.araknemu.game.exploration.event.MapJoined;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.FightBaseCase;
import fr.quatrevieux.araknemu.game.fight.ending.reward.FightReward;
import fr.quatrevieux.araknemu.game.fight.ending.reward.RewardType;
import fr.quatrevieux.araknemu.game.fight.event.FightFinished;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.game.quest.listener.ValidateFightObjectives;
import fr.quatrevieux.araknemu.game.quest.listener.ValidateMapObjectives;
import fr.quatrevieux.araknemu.network.game.out.info.ItemInformation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QuestServiceObjectivesTest extends FightBaseCase {
    private QuestService service;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.use(ResponseAction.class);
        pushQuests();

        service = container.get(QuestService.class);
    }

    @Test
    void objectivesShouldFilterOnCondition() {
        assertEquals("100,101,104", service.objectives(player, service.step(10)).stream().map(o -> Integer.toString(o.id())).collect(Collectors.joining(",")));
    }

    @Test
    void talkAgainShouldBeAvailableOnlyWhenOtherObjectivesAreValidated() {
        service.start(player, 3);

        assertEquals("100,101", ids());
        assertFalse(service.validate(player, 104));

        service.validate(player, 100);
        service.validate(player, 101);

        assertEquals("104", ids());
        assertTrue(service.validate(player, 104));

        // Objective 103 is not applicable : the step is completed
        assertEquals(11, player.quests().get(3).stepId());
    }

    @Test
    void canCompleteAndCompleteBringItems() throws Exception {
        dataSet.pushItemTemplates();
        service.start(player, 3);

        assertFalse(service.canComplete(player, 101));
        assertFalse(service.complete(player, 101));

        player.inventory().add(container.get(ItemService.class).create(284), 5);

        assertTrue(service.canComplete(player, 101));
        assertTrue(service.complete(player, 101));
        assertEquals(2, PlayerConditions.quantity(player, 284));
        assertTrue(player.quests().get(3).validated(101));
    }

    @Test
    void talkTo() throws Exception {
        dataSet.pushItemTemplates();
        service.start(player, 3);

        service.talkTo(player, 404);
        assertEquals("100,101", ids());

        // Talk objective validated, but not the bring one (no items)
        service.talkTo(player, 472);
        assertEquals("101", ids());

        player.inventory().add(container.get(ItemService.class).create(284), 3);

        // Bring objective, then the talk again one
        service.talkTo(player, 472);
        assertEquals(11, player.quests().get(3).stepId());
        assertEquals(0, PlayerConditions.quantity(player, 284));
        requestStack.assertOne(ItemInformation.lost(3, 284));

        service.talkTo(player, 878);
        assertTrue(player.quests().get(3).finished());
    }

    @Test
    void bringSouls() throws Exception {
        dataSet.pushItemTemplate(new ItemTemplate(7010, 85, "Pierre d'âme pleine", 1, Collections.emptyList(), 1, "", 0, "", 10));
        dataSet.pushQuestStep(new QuestStep(20, new int[] {200, 201}, 0, 0, new LinkedHashMap<>(), new int[0], new int[0], new int[0]));
        dataSet.pushQuestObjective(new QuestObjective(200, QuestObjective.BRING_SOUL, new String[] {"1077", "31", "2"}));
        dataSet.pushQuestObjective(new QuestObjective(201, QuestObjective.BRING_SOUL, new String[] {"1077", "34", "1"}));
        dataSet.pushQuest(new Quest(5, new int[] {20}));

        service.start(player, 5);

        assertFalse(service.canComplete(player, 200));
        assertFalse(service.canComplete(player, 201));

        player.inventory().add(container.get(ItemService.class).retrieve(7010, Arrays.asList(
            new ItemTemplateEffectEntry(Effect.SOUL_STONE_MONSTER, 1, 10, 31, ""),
            new ItemTemplateEffectEntry(Effect.SOUL_STONE_MONSTER, 1, 10, 36, ""),
            new ItemTemplateEffectEntry(Effect.SOUL_STONE_MONSTER, 1, 10, 31, "")
        )));

        assertTrue(service.canComplete(player, 200));
        assertFalse(service.canComplete(player, 201));

        // Only the npc of the objective validates the souls
        service.talkTo(player, 472);
        assertFalse(player.quests().get(5).validated(200));

        service.talkTo(player, 1077);
        assertTrue(player.quests().get(5).validated(200));
        assertFalse(player.quests().get(5).validated(201));

        // The other souls are kept into the stone
        InventoryEntry stone = player.inventory().stream().filter(entry -> entry.templateId() == 7010).findFirst().get();
        assertEquals(1, stone.effects().size());
        assertEquals(36, stone.effects().get(0).special());
    }

    @Test
    void talkToShouldIgnoreObjectivesValidatedByDialog() throws Exception {
        dataSet.pushResponseAction(new ResponseAction(9999, "QUEST_OBJ", "100"));
        service.start(player, 3);

        service.talkTo(player, 472);

        assertFalse(player.quests().get(3).validated(100));
    }

    @Test
    void talkToShouldIgnoreObjectivesValidatedByDialogWithSeveralObjectives() throws Exception {
        dataSet.pushResponseAction(new ResponseAction(9999, "QUEST_OBJ", "101,100"));
        service.start(player, 3);

        service.talkTo(player, 472);

        assertFalse(player.quests().get(3).validated(100));
    }

    @Test
    void discoverMap() throws Exception {
        dataSet.pushQuestStep(new QuestStep(20, new int[] {200, 201}, 0, 0, new LinkedHashMap<>(), new int[0], new int[0], new int[0]));
        dataSet.pushQuestObjective(new QuestObjective(200, QuestObjective.DISCOVER_MAP, new String[] {"10340"}));
        dataSet.pushQuestObjective(new QuestObjective(201, QuestObjective.DISCOVER_AREA, new String[] {"404"}));
        dataSet.pushQuest(new Quest(5, new int[] {20}));

        service.start(player, 5);

        ExplorationMap map = container.get(ExplorationMapService.class).load(10340);
        new ValidateMapObjectives(player, service).on(new MapJoined(map));

        assertTrue(player.quests().get(5).validated(200));
        assertFalse(player.quests().get(5).validated(201));
    }

    @Test
    void killMonsters() throws Exception {
        dataSet.pushQuestStep(new QuestStep(20, new int[] {200, 201, 202}, 0, 0, new LinkedHashMap<>(), new int[0], new int[0], new int[0]));
        dataSet.pushQuestObjective(new QuestObjective(200, QuestObjective.KILL_MONSTERS_IN_FIGHT, new String[] {"31", "1"}));
        dataSet.pushQuestObjective(new QuestObjective(201, QuestObjective.KILL_MONSTERS_IN_FIGHT, new String[] {"34", "2"}));
        dataSet.pushQuestObjective(new QuestObjective(202, QuestObjective.KILL_MONSTERS_IN_FIGHT, new String[] {"36", "1"}));
        dataSet.pushQuest(new Quest(5, new int[] {20}));

        service.start(player, 5);

        Fight fight = createPvmFight();
        ValidateFightObjectives listener = new ValidateFightObjectives(player.fighter(), service);

        FightReward reward = Mockito.mock(FightReward.class);

        Mockito.when(reward.type()).thenReturn(RewardType.LOOSER);
        listener.on(new FightFinished(reward));
        assertFalse(player.quests().get(5).validated(200));

        Mockito.when(reward.type()).thenReturn(RewardType.WINNER);
        listener.on(new FightFinished(reward));
        assertTrue(player.quests().get(5).validated(200));
        assertFalse(player.quests().get(5).validated(201));
        assertFalse(player.quests().get(5).validated(202));
    }

    @Test
    void fightMonstersShouldBeValidatedWhenLost() throws Exception {
        dataSet.pushQuestStep(new QuestStep(20, new int[] {200, 201, 202}, 0, 0, new LinkedHashMap<>(), new int[0], new int[0], new int[0]));
        dataSet.pushQuestObjective(new QuestObjective(200, QuestObjective.FIGHT_MONSTERS, new String[] {"31", "1"}));
        dataSet.pushQuestObjective(new QuestObjective(201, QuestObjective.FIGHT_MONSTERS, new String[] {"36", "1"}));
        dataSet.pushQuestObjective(new QuestObjective(202, QuestObjective.KILL_MONSTERS_IN_FIGHT, new String[] {"31", "1"}));
        dataSet.pushQuest(new Quest(5, new int[] {20}));

        service.start(player, 5);
        createPvmFight();

        FightReward reward = Mockito.mock(FightReward.class);

        Mockito.when(reward.type()).thenReturn(RewardType.LOOSER);
        new ValidateFightObjectives(player.fighter(), service).on(new FightFinished(reward));
        assertTrue(player.quests().get(5).validated(200));
        assertFalse(player.quests().get(5).validated(201));
        assertFalse(player.quests().get(5).validated(202));
    }

    @Test
    void sequentialStep() throws Exception {
        dataSet.pushQuestStep(new QuestStep(20, new int[] {200, 201, 202}, 0, 0, new LinkedHashMap<>(), new int[0], new int[0], new int[0], true));
        dataSet.pushQuestObjective(new QuestObjective(200, QuestObjective.TALK, new String[] {"472"}, "PG=404"));
        dataSet.pushQuestObjective(new QuestObjective(201, QuestObjective.TALK, new String[] {"473"}));
        dataSet.pushQuestObjective(new QuestObjective(202, QuestObjective.TALK, new String[] {"472"}));
        dataSet.pushQuest(new Quest(5, new int[] {20}));

        service.start(player, 5);

        // 200 is not applicable, and 202 is after 201
        assertEquals("201", ids());
        service.talkTo(player, 472);
        assertFalse(player.quests().get(5).validated(202));

        service.talkTo(player, 473);
        assertTrue(player.quests().validatedOnTalk(201));
        assertEquals("202", ids());

        service.talkTo(player, 472);
        assertTrue(player.quests().get(5).finished());
        assertTrue(player.quests().validatedOnTalk(202));
        assertFalse(player.quests().validatedOnTalk(201));
        assertTrue(container.get(fr.quatrevieux.araknemu.game.condition.ConditionParser.class).parse("QJ=202").check(player));
    }

    private String ids() {
        return service.pendingObjectives(player).stream().map(o -> Integer.toString(o.id())).collect(Collectors.joining(","));
    }

    private void pushQuests() throws Exception {
        dataSet.pushQuest(new Quest(3, new int[] {10, 11}));
        dataSet.pushQuestStep(new QuestStep(10, new int[] {100, 101, 103, 104}, 0, 0, new LinkedHashMap<>(), new int[0], new int[0], new int[0]));
        dataSet.pushQuestStep(new QuestStep(11, new int[] {102}, 0, 0, new LinkedHashMap<>(), new int[0], new int[0], new int[0]));
        dataSet.pushQuestObjective(new QuestObjective(100, QuestObjective.TALK, new String[] {"472"}));
        dataSet.pushQuestObjective(new QuestObjective(101, QuestObjective.BRING_ITEM, new String[] {"472", "284", "3"}));
        dataSet.pushQuestObjective(new QuestObjective(102, QuestObjective.TALK_AGAIN, new String[] {"878"}));
        dataSet.pushQuestObjective(new QuestObjective(103, QuestObjective.TALK, new String[] {"473"}, "PG=404"));
        dataSet.pushQuestObjective(new QuestObjective(104, QuestObjective.TALK_AGAIN, new String[] {"472"}));
    }
}
