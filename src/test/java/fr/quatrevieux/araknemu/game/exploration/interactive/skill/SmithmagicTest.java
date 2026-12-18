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

import fr.quatrevieux.araknemu.game.item.effect.ItemEffectTemplates;
import fr.arakne.utils.value.helper.RandomUtil;
import fr.quatrevieux.araknemu.data.constant.Job;
import fr.quatrevieux.araknemu.data.living.repository.player.PlayerJobRepository;
import fr.quatrevieux.araknemu.data.world.entity.environment.InteractiveObjectTemplate;
import fr.quatrevieux.araknemu.data.world.entity.job.JobSkill;
import fr.quatrevieux.araknemu.data.world.entity.job.JobTool;
import fr.quatrevieux.araknemu.data.world.repository.job.JobSkillRepository;
import fr.quatrevieux.araknemu.data.world.repository.job.JobToolRepository;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.exchange.ExchangeType;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.ExchangeDialog;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObject;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.job.JobExperience;
import fr.quatrevieux.araknemu.game.job.JobService;
import fr.quatrevieux.araknemu.game.job.smithmagic.SmithmagicExchangeParty;
import fr.quatrevieux.araknemu.game.job.smithmagic.SmithmagicService;
import fr.quatrevieux.araknemu.game.player.inventory.slot.WeaponSlot;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeCreated;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SmithmagicTest extends GameBaseCase {
    private ScheduledExecutorService executor;
    private ExplorationPlayer player;
    private InteractiveObject object;
    private JobService jobService;
    private SmithmagicService smithmagicService;
    private Smithmagic skill;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushMaps().pushSubAreas().pushAreas().pushItemTemplates().pushItemSets();
        dataSet.pushJobSkill(new JobSkill(169, 63, 0, 1));
        dataSet.pushJobSkill(new JobSkill(168, 63, 0, 10));
        dataSet.pushJobTool(new JobTool(63, 2416));

        player = explorationPlayer();
        executor = Executors.newSingleThreadScheduledExecutor();
        object = new InteractiveObject(
            player.map().get(267),
            new InteractiveObjectTemplate(7038, "Atelier Magique", new int[] {169, 168}, 0, 0, 0),
            executor
        );
        jobService = new JobService(container.get(PlayerJobRepository.class), container.get(JobSkillRepository.class), container.get(JobToolRepository.class));
        smithmagicService = new SmithmagicService(container.get(ItemService.class), jobService, new RandomUtil(), container.get(ItemEffectTemplates.class));
        skill = new Smithmagic(new JobSkill(169, 63, 0, 1), jobService, smithmagicService);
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
        assertEquals(169, skill.id());
        assertTrue(skill.instant());
    }

    @Test
    void startWithoutJob() throws Exception {
        equipTool();

        assertFalse(skill.start(player, object));
        assertFalse(player.interactions().busy());
    }

    @Test
    void startWithoutTool() {
        learn();

        assertFalse(skill.start(player, object));
        assertFalse(player.interactions().busy());
    }

    @Test
    void startLevelTooLow() throws Exception {
        learn();
        equipTool();

        assertFalse(new Smithmagic(new JobSkill(168, 63, 0, 10), jobService, smithmagicService).start(player, object));
        assertFalse(player.interactions().busy());
    }

    @Test
    void start() throws Exception {
        learn();
        equipTool();

        assertTrue(skill.start(player, object));
        assertTrue(player.interactions().get(ExchangeDialog.class).party() instanceof SmithmagicExchangeParty);
        requestStack.assertLast(ExchangeCreated.withData(ExchangeType.FACTORY_TABLE, "3;169"));

        // Already busy
        assertFalse(skill.start(player, object));
    }

    private void learn() {
        jobService.learn(player.player(), Job.JEWELLER).addExperience(JobExperience.min(65));
        jobService.learn(player.player(), Job.JEWELMAGUS);
    }

    private void equipTool() throws Exception {
        player.inventory().add(container.get(ItemService.class).create(2416)).move(WeaponSlot.SLOT_ID, 1);
        requestStack.clear();
    }
}
