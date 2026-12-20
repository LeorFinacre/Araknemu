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
import fr.quatrevieux.araknemu.data.world.entity.job.CraftRecipe;
import fr.quatrevieux.araknemu.data.world.entity.job.JobSkill;
import fr.quatrevieux.araknemu.data.world.entity.job.JobTool;
import fr.quatrevieux.araknemu.data.world.repository.job.CraftRecipeRepository;
import fr.quatrevieux.araknemu.data.world.repository.job.JobSkillRepository;
import fr.quatrevieux.araknemu.data.world.repository.job.JobToolRepository;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.exchange.ExchangeType;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.ExchangeDialog;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObject;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.job.JobService;
import fr.quatrevieux.araknemu.game.job.smithmagic.BreakingService;
import fr.quatrevieux.araknemu.game.job.craft.CraftService;
import fr.quatrevieux.araknemu.game.player.inventory.slot.WeaponSlot;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeCreated;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CraftTest extends GameBaseCase {
    private ScheduledExecutorService executor;
    private ExplorationPlayer player;
    private InteractiveObject object;
    private JobService jobService;
    private CraftService craftService;
    private Craft skill;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushMaps().pushSubAreas().pushAreas().pushItemTemplates().pushItemSets();
        dataSet.pushJobSkill(new JobSkill(6, 2, 303, 1));
        dataSet.pushJobSkill(new JobSkill(101, 2, 0, 1));
        dataSet.pushJobSkill(new JobSkill(102, 2, 0, 10));
        dataSet.pushJobSkill(new JobSkill(103, 2, 0, 1));
        dataSet.pushJobTool(new JobTool(2, 2416));
        dataSet.pushCraftRecipe(new CraftRecipe(101, 459, Collections.singletonMap(303, 2)));
        dataSet.pushCraftRecipe(new CraftRecipe(102, 460, Collections.singletonMap(303, 2)));
        dataSet.pushCraftRecipe(new CraftRecipe(121, 1882, Collections.singletonMap(303, 4))); // Skill without job : Concasser des ressources

        player = explorationPlayer();
        executor = Executors.newSingleThreadScheduledExecutor();
        object = new InteractiveObject(
            player.map().get(267),
            new InteractiveObjectTemplate(7003, "Scie", new int[] {101}, 0, 0, 0),
            executor
        );
        jobService = new JobService(container.get(PlayerJobRepository.class), container.get(JobSkillRepository.class), container.get(JobToolRepository.class));
        craftService = new CraftService(container.get(CraftRecipeRepository.class), jobService, container.get(ItemService.class), new RandomUtil(), executor, container.get(BreakingService.class));
        skill = new Craft(new JobSkill(101, 2, 0, 1), jobService, craftService);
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
        assertEquals(101, skill.id());
        assertTrue(skill.instant());
    }

    @Test
    void craftSkills() {
        // Harvest skills and skills without recipe are ignored, except "Briser un objet" (181)
        assertEquals(Arrays.asList(101, 102, 121, 181), craftService.skills().stream().map(JobSkill::id).sorted().collect(Collectors.toList()));
        assertEquals(CraftService.NO_JOB, craftService.skills().stream().filter(s -> s.id() == 181).findFirst().get().jobId());

        // The recipes of a skill of no job are a craft skill without job
        JobSkill base = craftService.skills().stream().filter(s -> s.id() == 121).findFirst().get();
        assertEquals(CraftService.NO_JOB, base.jobId());
        assertEquals(1, base.minLevel());
    }

    @Test
    void startWithoutJobForASkillWithoutJob() throws Exception {
        Craft baseSkill = new Craft(new JobSkill(121, CraftService.NO_JOB, 0, 1), jobService, craftService);

        assertTrue(baseSkill.start(player, object));
        assertTrue(player.interactions().is(ExchangeDialog.class));
        requestStack.assertLast(ExchangeCreated.withData(ExchangeType.FACTORY_TABLE, CraftService.BASE_CRAFT_SLOTS + ";121"));
    }

    @Test
    void startWithoutJob() throws Exception {
        equipTool();

        assertFalse(skill.start(player, object));
        assertFalse(player.interactions().busy());
    }

    @Test
    void startWithoutTool() {
        jobService.learn(player.player(), Job.LUMBERJACK);

        assertFalse(skill.start(player, object));
        assertFalse(player.interactions().busy());
    }

    @Test
    void startLevelTooLow() throws Exception {
        jobService.learn(player.player(), Job.LUMBERJACK);
        equipTool();

        assertFalse(new Craft(new JobSkill(102, 2, 0, 10), jobService, craftService).start(player, object));
        assertFalse(player.interactions().busy());
    }

    @Test
    void start() throws Exception {
        jobService.learn(player.player(), Job.LUMBERJACK);
        equipTool();

        assertTrue(skill.start(player, object));
        assertTrue(player.interactions().is(ExchangeDialog.class));
        requestStack.assertLast(ExchangeCreated.withData(ExchangeType.FACTORY_TABLE, "2;101"));

        // Already busy
        assertFalse(skill.start(player, object));
    }

    private void equipTool() throws Exception {
        player.inventory().add(container.get(ItemService.class).create(2416)).move(WeaponSlot.SLOT_ID, 1);
        requestStack.clear();
    }
}
