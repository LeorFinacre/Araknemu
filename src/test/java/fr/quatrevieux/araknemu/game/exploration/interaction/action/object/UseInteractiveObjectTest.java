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

package fr.quatrevieux.araknemu.game.exploration.interaction.action.object;

import fr.arakne.utils.value.helper.RandomUtil;
import fr.arakne.utils.maps.constant.Direction;
import fr.quatrevieux.araknemu.data.world.entity.environment.InteractiveObjectTemplate;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.ActionType;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObject;
import fr.quatrevieux.araknemu.game.exploration.interactive.skill.DrawWater;
import fr.quatrevieux.araknemu.game.exploration.interactive.skill.Skill;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.network.game.out.game.action.GameActionResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UseInteractiveObjectTest extends GameBaseCase {
    private ScheduledExecutorService executor;
    private ExplorationPlayer player;
    private InteractiveObject object;
    private DrawWater skill;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushMaps().pushSubAreas().pushAreas().pushItemTemplates();
        dataSet.pushItemTemplate(new ItemTemplate(311, 48, "Eau potable", 1, new ArrayList<>(), 1, "", 0, "", 1));

        player = explorationPlayer();
        executor = Executors.newSingleThreadScheduledExecutor();
        object = new InteractiveObject(
            player.map().get(267),
            new InteractiveObjectTemplate(3801, "Puits", new int[] {102}, 1500, 120000, 4),
            executor
        );
        skill = new DrawWater(container.get(ItemService.class), new RandomUtil());
        requestStack.clear();
    }

    @Override
    @AfterEach
    public void tearDown() throws fr.quatrevieux.araknemu.core.di.ContainerException {
        executor.shutdownNow();
        super.tearDown();
    }

    @Test
    void getters() {
        UseInteractiveObject action = new UseInteractiveObject(player, object, skill);

        assertSame(player, action.performer());
        assertSame(object, action.object());
        assertSame(skill, action.skill());
        assertEquals(ActionType.INTERACTIVE_OBJECT_ACTION, action.type());
        assertArrayEquals(new Object[] {"267,1500,4"}, action.arguments());
    }

    @Test
    void startTooFar() {
        player.interactions().push(new UseInteractiveObject(player, object, skill));

        requestStack.assertLast(GameActionResponse.NOOP);
        assertFalse(player.interactions().busy());
        assertTrue(object.available());
    }

    @Test
    void startNotAvailable() {
        player.changeCell(281);
        object.change(InteractiveObject.STATE_USED, false);
        requestStack.clear();

        player.interactions().push(new UseInteractiveObject(player, object, skill));

        requestStack.assertLast(GameActionResponse.NOOP);
        assertFalse(player.interactions().busy());
    }

    @Test
    void startSuccess() {
        player.changeCell(281);
        requestStack.clear();

        player.interactions().push(new UseInteractiveObject(player, object, skill));

        assertTrue(player.interactions().busy());
        assertFalse(object.available());
        requestStack.assertLast("GA1;501;" + player.id() + ";267,1500,4");
    }

    @Test
    void startShouldWaitForTheAuraLoadingWhenFacingSouth() throws Exception {
        dataSet.pushExperience();
        player.player().properties().experience().add(10000000000L);
        player.move(player.map().get(281), Direction.SOUTH);
        requestStack.clear();

        player.interactions().push(new UseInteractiveObject(player, object, skill));

        assertTrue(player.interactions().busy());
        assertFalse(object.available());
        requestStack.assertNotContainsPrefix("GA1;501");

        Thread.sleep(UseInteractiveObject.AURA_LOADING_DELAY + 100);
        requestStack.assertLast("GA1;501;" + player.id() + ";267,1500,4");
    }

    @Test
    void startWithoutAuraFacingSouthShouldNotWait() {
        player.move(player.map().get(281), Direction.SOUTH);
        requestStack.clear();

        player.interactions().push(new UseInteractiveObject(player, object, skill));

        requestStack.assertLast("GA1;501;" + player.id() + ";267,1500,4");
    }

    @Test
    void cancelDuringTheAuraLoading() throws Exception {
        dataSet.pushExperience();
        player.player().properties().experience().add(10000000000L);
        player.move(player.map().get(281), Direction.SOUTH);
        player.interactions().push(new UseInteractiveObject(player, object, skill));
        requestStack.clear();

        player.interactions().cancel(1, null);
        Thread.sleep(UseInteractiveObject.AURA_LOADING_DELAY + 100);

        requestStack.assertNotContainsPrefix("GA1;501");
        assertTrue(object.available());
    }

    @Test
    void startOnTheObjectCell() {
        player.changeCell(267);
        requestStack.clear();

        player.interactions().push(new UseInteractiveObject(player, object, skill));

        requestStack.assertLast(GameActionResponse.NOOP);
        assertFalse(player.interactions().busy());
        assertTrue(object.available());
    }

    @Test
    void startInRangeOfTheSkill() {
        Skill rangeSkill = Mockito.mock(Skill.class);
        Mockito.when(rangeSkill.range(player, object)).thenReturn(3);
        Mockito.when(rangeSkill.start(player, object)).thenReturn(true);

        player.changeCell(253);
        requestStack.clear();

        player.interactions().push(new UseInteractiveObject(player, object, rangeSkill));
        Mockito.verify(rangeSkill).start(player, object);
    }

    @Test
    void startOutOfRangeOfTheSkill() {
        Skill rangeSkill = Mockito.mock(Skill.class);
        Mockito.when(rangeSkill.range(player, object)).thenReturn(3);

        player.changeCell(100);
        requestStack.clear();

        player.interactions().push(new UseInteractiveObject(player, object, rangeSkill));
        Mockito.verify(rangeSkill, Mockito.never()).start(player, object);
        requestStack.assertLast(GameActionResponse.NOOP);
    }

    @Test
    void argumentsWithToolAnimation() {
        Skill toolSkill = Mockito.mock(Skill.class);
        Mockito.when(toolSkill.duration(player, object)).thenReturn(3000);
        Mockito.when(toolSkill.animation(player, object)).thenReturn(Skill.TOOL_ANIMATION);

        assertArrayEquals(new Object[] {"267,3000"}, new UseInteractiveObject(player, object, toolSkill).arguments());
    }

    @Test
    void startInstantSkill() {
        Skill instantSkill = Mockito.mock(Skill.class);
        Mockito.when(instantSkill.instant()).thenReturn(true);
        Mockito.when(instantSkill.start(player, object)).thenReturn(true);

        player.changeCell(281);
        requestStack.clear();

        player.interactions().push(new UseInteractiveObject(player, object, instantSkill));

        Mockito.verify(instantSkill).start(player, object);
        assertFalse(player.interactions().busy());
        assertTrue(object.available());
        requestStack.assertEmpty();
    }

    @Test
    void end() {
        player.changeCell(281);
        player.interactions().push(new UseInteractiveObject(player, object, skill));

        player.interactions().end(1);

        assertFalse(player.interactions().busy());
        assertEquals(InteractiveObject.STATE_USED, object.state());
    }

    @Test
    void cancel() {
        player.changeCell(281);
        player.interactions().push(new UseInteractiveObject(player, object, skill));

        player.interactions().cancel(1, null);

        assertFalse(player.interactions().busy());
        assertTrue(object.available());
    }
}
