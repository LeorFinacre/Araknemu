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

package fr.quatrevieux.araknemu.game.exploration.interactive.skill;

import fr.arakne.utils.value.helper.RandomUtil;
import fr.quatrevieux.araknemu.data.constant.Job;
import fr.quatrevieux.araknemu.data.living.repository.player.PlayerJobRepository;
import fr.quatrevieux.araknemu.data.world.entity.environment.InteractiveObjectTemplate;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate;
import fr.quatrevieux.araknemu.data.world.entity.job.JobSkill;
import fr.quatrevieux.araknemu.data.world.entity.job.JobTool;
import fr.quatrevieux.araknemu.data.world.repository.job.JobSkillRepository;
import fr.quatrevieux.araknemu.data.world.repository.job.JobToolRepository;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObject;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.job.JobService;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.game.player.inventory.slot.WeaponSlot;
import fr.quatrevieux.araknemu.network.game.out.game.ObjectFrame;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import fr.quatrevieux.araknemu.network.game.out.info.ItemInformation;
import fr.quatrevieux.araknemu.network.game.out.info.QuantityGained;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import fr.quatrevieux.araknemu.game.job.protector.ResourceProtectorService;

import java.util.ArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HarvestTest extends GameBaseCase {
    private ScheduledExecutorService executor;
    private ExplorationPlayer player;
    private InteractiveObject object;
    private JobService jobService;
    private Harvest skill;
    private ResourceProtectorService protectorService;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushMaps().pushSubAreas().pushAreas().pushItemTemplates().pushItemSets();
        dataSet.pushItemTemplate(new ItemTemplate(303, 38, "Bois de Frêne", 1, new ArrayList<>(), 5, "", 0, "", 1));
        dataSet.pushItemTemplate(new ItemTemplate(10000, 38, "Very heavy", 1, new ArrayList<>(), 100000, "", 0, "", 1));
        dataSet.pushJobSkill(new JobSkill(6, 2, 303, 1));
        dataSet.pushJobSkill(new JobSkill(10, 2, 460, 30));
        dataSet.pushJobTool(new JobTool(2, 2416));

        player = explorationPlayer();
        executor = Executors.newSingleThreadScheduledExecutor();
        object = new InteractiveObject(
            player.map().get(267),
            new InteractiveObjectTemplate(7500, "Frêne", new int[] {6}, 0, 100, 4),
            executor
        );
        jobService = new JobService(container.get(PlayerJobRepository.class), container.get(JobSkillRepository.class), container.get(JobToolRepository.class));
        protectorService = Mockito.mock(ResourceProtectorService.class);
        skill = new Harvest(new JobSkill(6, 2, 303, 1), jobService, container.get(ItemService.class), new RandomUtil(), protectorService);
        requestStack.clear();
    }

    @Override
    @AfterEach
    public void tearDown() throws fr.quatrevieux.araknemu.core.di.ContainerException {
        executor.shutdownNow();
        super.tearDown();
    }

    @Test
    void id() {
        assertEquals(6, skill.id());
        assertFalse(skill.instant());
    }

    @Test
    void startWithoutJob() throws Exception {
        equipTool();

        assertFalse(skill.start(player, object));
        assertTrue(object.available());
    }

    @Test
    void startWithoutTool() {
        jobService.learn(player.player(), Job.LUMBERJACK);

        assertFalse(skill.start(player, object));
        assertTrue(object.available());
    }

    @Test
    void startLevelTooLow() throws Exception {
        learnAndEquip();
        skill = new Harvest(new JobSkill(10, 2, 460, 30), jobService, container.get(ItemService.class), new RandomUtil(), protectorService);

        assertFalse(skill.start(player, object));
        assertTrue(object.available());
    }

    @Test
    void startNotAvailable() throws Exception {
        learnAndEquip();
        object.change(InteractiveObject.STATE_USED, false);

        assertFalse(skill.start(player, object));
    }

    @Test
    void startInventoryFull() throws Exception {
        learnAndEquip();
        player.inventory().add(container.get(ItemService.class).create(10000));
        requestStack.clear();

        assertFalse(skill.start(player, object));
        assertTrue(object.available());
        requestStack.assertLast(Information.harvestLost());
    }

    @Test
    void start() throws Exception {
        learnAndEquip();

        assertTrue(skill.start(player, object));

        assertEquals(InteractiveObject.STATE_IN_USE, object.state());
        requestStack.assertLast(new ObjectFrame(267, InteractiveObject.STATE_IN_USE, false));
    }

    @Test
    void end() throws Exception {
        learnAndEquip();
        skill.start(player, object);
        skill.end(player, object);

        assertEquals(InteractiveObject.STATE_USED, object.state());

        InventoryEntry wood = resource();

        assertNotNull(wood);
        assertTrue(wood.quantity() >= 1 && wood.quantity() <= 2);
        assertEquals(10, player.player().jobs().get(Job.LUMBERJACK).experience());
        requestStack.assertOne(new QuantityGained(player.id(), wood.quantity()));
        requestStack.assertOne("JX|2;1;0;10;50");

        Thread.sleep(300);

        assertTrue(object.available());
        requestStack.assertLast(new ObjectFrame(267, InteractiveObject.STATE_RESPAWNING, true));
    }

    @Test
    void endWithQuantityRate() throws Exception {
        skill = new Harvest(new JobSkill(6, 2, 303, 1), jobService, container.get(ItemService.class), new RandomUtil(), protectorService, 0, p -> p == player.player() ? 2.0 : 1);

        learnAndEquip();
        skill.start(player, object);
        skill.end(player, object);

        InventoryEntry wood = resource();

        // 1 or 2 resources at level 1, doubled
        assertTrue(wood.quantity() == 2 || wood.quantity() == 4);
        requestStack.assertOne(new QuantityGained(player.id(), wood.quantity()));
        assertEquals(10, player.player().jobs().get(Job.LUMBERJACK).experience());
    }

    @Test
    void endWithProtectorAttack() throws Exception {
        learnAndEquip();
        skill.start(player, object);
        Mockito.when(protectorService.attack(Mockito.eq(player), Mockito.any(), Mockito.eq(303))).thenReturn(true);
        requestStack.clear();

        skill.end(player, object);

        assertEquals(InteractiveObject.STATE_USED, object.state());
        assertNull(resource());
        assertEquals(0, player.player().jobs().get(Job.LUMBERJACK).experience());
    }

    @Test
    void endInventoryFull() throws Exception {
        learnAndEquip();
        skill.start(player, object);
        player.inventory().add(container.get(ItemService.class).create(10000));
        requestStack.clear();

        skill.end(player, object);

        assertEquals(InteractiveObject.STATE_USED, object.state());
        assertNull(resource());
        assertEquals(0, player.player().jobs().get(Job.LUMBERJACK).experience());
        requestStack.assertLast(Information.harvestLost());
    }

    @Test
    void endToolRemoved() throws Exception {
        InventoryEntry tool = learnAndEquip();
        skill.start(player, object);
        tool.move(-1, 1);

        skill.end(player, object);

        assertEquals(InteractiveObject.STATE_USED, object.state());
        assertNull(resource());
    }

    @Test
    void cancel() throws Exception {
        learnAndEquip();
        skill.start(player, object);
        skill.cancel(player, object);

        assertTrue(object.available());
        requestStack.assertLast(new ObjectFrame(267, InteractiveObject.STATE_AVAILABLE, true));
    }

    @Test
    void rangeOfTheFishingRod() throws Exception {
        dataSet.pushWeaponTemplates();
        assertEquals(1, skill.range(player, object));

        player.inventory().add(container.get(ItemService.class).create(88)).move(WeaponSlot.SLOT_ID, 1);

        assertEquals(6, skill.range(player, object));
    }

    @Test
    void duration() throws Exception {
        assertEquals(0, skill.duration(player, object));

        learnAndEquip();

        assertEquals(12000, skill.duration(player, object));
        assertEquals(Skill.TOOL_ANIMATION, skill.animation(player, object));
        assertEquals(1, skill.range(player, object));
    }

    @Test
    void endWithRareResource() throws Exception {
        dataSet.pushItemTemplate(new ItemTemplate(289, 38, "Blé", 1, new ArrayList<>(), 1, "", 0, "", 1));
        dataSet.pushItemTemplate(new ItemTemplate(2018, 38, "Blé d'Or", 1, new ArrayList<>(), 1, "", 0, "", 1));
        skill = new Harvest(new JobSkill(6, 2, 289, 1), jobService, container.get(ItemService.class), new RandomUtil(), protectorService, 100);

        learnAndEquip();
        skill.start(player, object);
        skill.end(player, object);

        assertNotNull(resource(289));
        assertEquals(1, resource(2018).quantity());
        requestStack.assertLast(ItemInformation.obtained(1, 2018));
    }

    @Test
    void endWithoutRareChance() throws Exception {
        dataSet.pushItemTemplate(new ItemTemplate(289, 38, "Blé", 1, new ArrayList<>(), 1, "", 0, "", 1));
        dataSet.pushItemTemplate(new ItemTemplate(2018, 38, "Blé d'Or", 1, new ArrayList<>(), 1, "", 0, "", 1));
        skill = new Harvest(new JobSkill(6, 2, 289, 1), jobService, container.get(ItemService.class), new RandomUtil(), protectorService, 0);

        learnAndEquip();
        skill.start(player, object);
        skill.end(player, object);

        assertNotNull(resource(289));
        assertNull(resource(2018));
    }

    @Test
    void endResourceWithoutRareVariant() throws Exception {
        skill = new Harvest(new JobSkill(6, 2, 303, 1), jobService, container.get(ItemService.class), new RandomUtil(), protectorService, 100);

        learnAndEquip();
        skill.start(player, object);
        skill.end(player, object);

        assertNotNull(resource());

        for (InventoryEntry entry : player.inventory()) {
            assertTrue(entry.templateId() == 303 || entry.templateId() == 2416, "Only the tool and the wood");
        }
    }

    private InventoryEntry learnAndEquip() throws Exception {
        jobService.learn(player.player(), Job.LUMBERJACK);

        return equipTool();
    }

    private InventoryEntry equipTool() throws Exception {
        InventoryEntry entry = player.inventory().add(container.get(ItemService.class).create(2416));
        entry.move(WeaponSlot.SLOT_ID, 1);
        requestStack.clear();

        return entry;
    }

    private InventoryEntry resource() {
        return resource(303);
    }

    private InventoryEntry resource(int templateId) {
        for (InventoryEntry entry : player.inventory()) {
            if (entry.templateId() == templateId) {
                return entry;
            }
        }

        return null;
    }
}
