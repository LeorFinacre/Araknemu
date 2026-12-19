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

import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.constant.Emote;
import fr.quatrevieux.araknemu.data.living.entity.player.PlayerQuest;
import fr.quatrevieux.araknemu.data.living.repository.player.PlayerQuestRepository;
import fr.quatrevieux.araknemu.data.world.entity.quest.Quest;
import fr.quatrevieux.araknemu.data.world.entity.quest.QuestObjective;
import fr.quatrevieux.araknemu.data.world.entity.quest.QuestStep;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.event.PlayerLoaded;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QuestServiceTest extends GameBaseCase {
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
    void getters() {
        assertEquals(3, service.quest(3).id());
        assertNull(service.quest(404));
        assertEquals(10, service.step(10).id());
        assertNull(service.step(404));
        assertEquals(QuestObjective.TALK, service.objective(100).type());
        assertNull(service.objective(404));
    }

    @Test
    void start() {
        GameQuest quest = service.start(player, 3);

        assertSame(quest, player.quests().get(3));
        assertEquals(10, quest.stepId());
        assertFalse(quest.finished());
        assertTrue(container.get(PlayerQuestRepository.class).has(new PlayerQuest(player.id(), 3, 0)));
        requestStack.assertLast(new Information(54, 3));
    }

    @Test
    void startErrors() {
        assertThrows(QuestException.class, () -> service.start(player, 404));

        service.start(player, 3);
        assertThrows(QuestException.class, () -> service.start(player, 3));
    }

    @Test
    void validateNotStarted() {
        assertFalse(service.validate(player, 100));
        assertNull(service.pending(player, 100));
    }

    @Test
    void validateObjectiveOfAnotherStep() {
        service.start(player, 3);

        assertFalse(service.validate(player, 102));
    }

    @Test
    void validateObjective() {
        service.start(player, 3);
        requestStack.clear();

        assertTrue(service.validate(player, 100));
        requestStack.assertLast(new Information(55, 3));

        GameQuest quest = player.quests().get(3);

        assertEquals(10, quest.stepId());
        assertTrue(quest.validated(100));
        assertFalse(quest.validated(101));
        assertArrayEquals(new int[] {100}, container.get(PlayerQuestRepository.class).get(quest.entity()).validatedObjectives());

        assertFalse(service.validate(player, 100));
    }

    @Test
    void completeStepShouldGiveRewardsAndGoToNextStep() {
        long xp = player.properties().experience().current();
        long kamas = player.inventory().kamas();

        service.start(player, 3);
        service.validate(player, 100);
        requestStack.clear();
        service.validate(player, 101);

        GameQuest quest = player.quests().get(3);

        assertEquals(11, quest.stepId());
        assertFalse(quest.finished());
        assertFalse(quest.validated(100));
        assertEquals(xp + 1000, player.properties().experience().current());
        assertEquals(kamas + 50, player.inventory().kamas());
        assertTrue(player.emotes().has(Emote.APPLAUSE));

        int salt = 0;

        for (InventoryEntry entry : player.inventory()) {
            if (entry.templateId() == 284) {
                salt += entry.quantity();
            }
        }

        assertEquals(2, salt);
        requestStack.assertLast(new Information(55, 3));
    }

    @Test
    void completeLastStepShouldFinishTheQuest() {
        service.start(player, 3);
        service.validate(player, 100);
        service.validate(player, 101);
        requestStack.clear();

        assertTrue(service.validate(player, 102));

        GameQuest quest = player.quests().get(3);

        assertTrue(quest.finished());
        assertEquals(11, quest.stepId());
        assertTrue(container.get(PlayerQuestRepository.class).get(quest.entity()).finished());
        requestStack.assertLast(new Information(56, 3));
        assertFalse(service.validate(player, 102));
    }

    @Test
    void finishAlignmentQuestShouldAddAlignmentLevel() {
        player.properties().alignment().change(Alignment.BONTARIAN);
        player.properties().alignment().setLevel(19);

        service.start(player, 6);
        service.validate(player, 120);
        assertEquals(19, player.properties().alignment().level());

        assertTrue(service.validate(player, 130));

        assertTrue(player.quests().get(6).finished());
        assertEquals(20, player.properties().alignment().level());
        requestStack.assertLast(new Information(56, 6));
    }

    @Test
    void repeatableQuest() {
        service.start(player, 5);
        assertTrue(service.validate(player, 120));

        GameQuest quest = player.quests().get(5);

        assertTrue(quest.finished());
        assertNotNull(quest.entity().finishedAt());
        assertNotNull(container.get(PlayerQuestRepository.class).get(quest.entity()).finishedAt());

        // The delay is not elapsed
        assertFalse(quest.restartable());
        assertFalse(player.quests().canStart(5));
        assertThrows(QuestException.class, () -> service.start(player, 5));

        quest.entity().setFinishedAt(Instant.now().minusSeconds(3601));
        assertTrue(quest.restartable());
        assertTrue(player.quests().canStart(5));
        requestStack.clear();

        GameQuest restarted = service.start(player, 5);

        assertSame(restarted, player.quests().get(5));
        assertFalse(restarted.finished());
        assertNull(restarted.entity().finishedAt());
        assertEquals(12, restarted.stepId());
        assertFalse(restarted.validated(120));
        assertFalse(container.get(PlayerQuestRepository.class).get(restarted.entity()).finished());
        requestStack.assertLast(new Information(54, 5));
    }

    @Test
    void notRepeatableQuestCannotBeStartedAgain() {
        service.start(player, 3);
        player.quests().get(3).entity().setFinished(true);
        player.quests().get(3).entity().setFinishedAt(Instant.now().minusSeconds(100000));

        assertFalse(player.quests().get(3).restartable());
        assertFalse(player.quests().canStart(3));
        assertThrows(QuestException.class, () -> service.start(player, 3));
    }

    @Test
    void repeatableQuestFinishedWithoutDateCanBeStartedAgain() throws Exception {
        container.get(PlayerQuestRepository.class).add(new PlayerQuest(player.id(), 5, 12, true, new int[0]));
        service.listeners()[0].on(new PlayerLoaded(player));

        assertTrue(player.quests().get(5).restartable());
        assertTrue(player.quests().canStart(5));
    }

    @Test
    void forget() {
        assertFalse(service.forget(player, 3));

        service.start(player, 3);

        assertTrue(service.forget(player, 3));
        assertFalse(player.quests().has(3));
        assertFalse(container.get(PlayerQuestRepository.class).has(new PlayerQuest(player.id(), 3, 0)));
    }

    @Test
    void loadOnPlayerLoaded() throws Exception {
        container.get(PlayerQuestRepository.class).add(new PlayerQuest(player.id(), 3, 11, false, new int[] {102}));
        container.get(PlayerQuestRepository.class).add(new PlayerQuest(player.id(), 404, 1));

        GamePlayer other = makeOtherPlayer();
        container.get(PlayerQuestRepository.class).add(new PlayerQuest(other.id(), 3, 10));

        service.listeners()[0].on(new PlayerLoaded(player));

        GameQuest quest = player.quests().get(3);

        assertNotNull(quest);
        assertEquals(11, quest.stepId());
        assertTrue(quest.validated(102));
        assertFalse(player.quests().has(404));
        assertEquals(1, player.quests().all().size());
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

        // Repeatable quest, every hour
        dataSet.pushQuest(new Quest(5, new int[] {12}, 3600));
        dataSet.pushQuestStep(new QuestStep(12, new int[] {120}, 0, 0, new LinkedHashMap<>(), new int[0], new int[0], new int[0]));
        dataSet.pushQuestObjective(new QuestObjective(120, QuestObjective.TALK, new String[] {"472"}));

        dataSet.pushQuest(new Quest(6, new int[] {12, 13}, -1, 1));
        dataSet.pushQuestStep(new QuestStep(13, new int[] {130}, 0, 0, new LinkedHashMap<>(), new int[0], new int[0], new int[0]));
        dataSet.pushQuestObjective(new QuestObjective(130, QuestObjective.TALK, new String[] {"472"}));
    }
}
