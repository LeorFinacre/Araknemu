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

package fr.quatrevieux.araknemu.game.job.craft;

import fr.arakne.utils.value.helper.RandomUtil;
import fr.quatrevieux.araknemu.data.living.repository.player.PlayerJobRepository;
import fr.quatrevieux.araknemu.data.world.entity.environment.InteractiveObjectTemplate;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate;
import fr.quatrevieux.araknemu.data.world.entity.job.CraftRecipe;
import fr.quatrevieux.araknemu.data.world.entity.job.JobSkill;
import fr.quatrevieux.araknemu.data.world.entity.job.JobTool;
import fr.quatrevieux.araknemu.data.world.repository.job.CraftRecipeRepository;
import fr.quatrevieux.araknemu.data.world.repository.job.JobSkillRepository;
import fr.quatrevieux.araknemu.data.world.repository.job.JobToolRepository;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObject;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObjectService;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.player.PlayerService;
import fr.quatrevieux.araknemu.game.job.GameJob;
import fr.quatrevieux.araknemu.data.constant.Job;
import fr.quatrevieux.araknemu.game.job.JobService;
import fr.quatrevieux.araknemu.game.job.smithmagic.BreakingService;
import fr.quatrevieux.araknemu.game.player.inventory.slot.WeaponSlot;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

/**
 * Base test case of the public mode : a lumberjack crafter, a workshop on the map, and a customer
 */
public abstract class AbstractPublicModeTestCase extends GameBaseCase {
    protected ScheduledExecutorService executor;
    protected JobService jobService;
    protected CraftService craftService;
    protected RandomUtil random;
    protected InteractiveObjectService interactiveObjectService;
    protected CraftPublicModeService service;
    protected ExplorationPlayer player;
    protected ExplorationPlayer other;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushMaps().pushSubAreas().pushAreas().pushItemTemplates().pushItemSets();
        dataSet.pushItemTemplate(new ItemTemplate(90001, 38, "Plank", 1, new ArrayList<>(), 1, "", 0, "", 1));
        dataSet.pushItemTemplate(new ItemTemplate(90002, 38, "Nail", 1, new ArrayList<>(), 1, "", 0, "", 1));
        dataSet.pushItemTemplate(new ItemTemplate(90003, 38, "Box", 1, new ArrayList<>(), 1, "", 0, "", 1));
        dataSet.pushItemTemplate(new ItemTemplate(90004, 38, "Other", 1, new ArrayList<>(), 1, "", 0, "", 1));
        dataSet.pushJobSkill(new JobSkill(6, 2, 303, 1));
        dataSet.pushJobSkill(new JobSkill(101, 2, 0, 1));
        dataSet.pushJobSkill(new JobSkill(103, 2, 0, 1));
        dataSet.pushJobTool(new JobTool(2, 2416));

        Map<Integer, Integer> ingredients = new LinkedHashMap<>();
        ingredients.put(90001, 2);
        ingredients.put(90002, 1);
        dataSet.pushCraftRecipe(new CraftRecipe(101, 90003, ingredients));

        player = explorationPlayer();
        other = makeExplorationPlayer(makeOtherPlayer(50));
        other.changeMap(player.map(), 123);

        executor = Executors.newSingleThreadScheduledExecutor();
        random = new RandomUtil();
        jobService = new JobService(container.get(PlayerJobRepository.class), container.get(JobSkillRepository.class), container.get(JobToolRepository.class));
        craftService = new CraftService(container.get(CraftRecipeRepository.class), jobService, container.get(ItemService.class), random, executor, container.get(BreakingService.class));

        // The map has a saw (skill 101) and a tree (harvest skill 6)
        interactiveObjectService = Mockito.mock(InteractiveObjectService.class);
        Mockito.when(interactiveObjectService.all(Mockito.any())).thenReturn(Arrays.asList(
            new InteractiveObject(player.map().get(267), new InteractiveObjectTemplate(7003, "Scie", new int[] {101}, 0, 0, 0), executor),
            new InteractiveObject(player.map().get(268), new InteractiveObjectTemplate(1, "Frene", new int[] {6}, 0, 0, 0), executor)
        ));

        service = new CraftPublicModeService(jobService, craftService, interactiveObjectService, container.get(PlayerService.class));
        requestStack.clear();
    }

    @Override
    @AfterEach
    public void tearDown() throws fr.quatrevieux.araknemu.core.di.ContainerException {
        executor.shutdownNow();
        super.tearDown();
    }

    /**
     * Learn the lumberjack job, and equip its tool
     */
    protected GameJob crafter(ExplorationPlayer crafter) throws Exception {
        final GameJob job = jobService.learn(crafter.player(), Job.LUMBERJACK);

        crafter.inventory().add(container.get(ItemService.class).create(2416)).move(WeaponSlot.SLOT_ID, 1);
        crafter.player().jobs().setPublicMode(true);
        crafter.changeCell(nextToTheSaw());
        requestStack.clear();

        return job;
    }

    /**
     * A cell next to the saw (cell 267)
     */
    protected int nextToTheSaw() {
        for (int cell = 0; cell < player.map().size(); ++cell) {
            if (cell != 268 && fr.quatrevieux.araknemu.game.exploration.map.cell.Adjacency.adjacent(player.map().get(267), cell)) {
                return cell;
            }
        }

        throw new IllegalStateException();
    }

    /**
     * Set the random seed to get the expected result
     */
    protected void roll(boolean success, int chance) {
        for (long seed = 0; ; ++seed) {
            random.setSeed(seed);

            if ((random.rand(1, 100) <= chance) == success) {
                random.setSeed(seed);
                return;
            }
        }
    }
}
