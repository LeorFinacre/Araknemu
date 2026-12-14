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

package fr.quatrevieux.araknemu.game.job;

import fr.quatrevieux.araknemu.data.constant.Job;
import fr.quatrevieux.araknemu.data.living.entity.player.PlayerJob;
import fr.quatrevieux.araknemu.data.living.repository.player.PlayerJobRepository;
import fr.quatrevieux.araknemu.data.world.entity.job.JobSkill;
import fr.quatrevieux.araknemu.data.world.entity.job.JobTool;
import fr.quatrevieux.araknemu.data.world.repository.job.JobSkillRepository;
import fr.quatrevieux.araknemu.data.world.repository.job.JobToolRepository;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.listener.player.job.SendJobTool;
import fr.quatrevieux.araknemu.game.listener.player.job.SendJobs;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.event.GameJoined;
import fr.quatrevieux.araknemu.game.player.event.PlayerLoaded;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.game.player.inventory.event.EquipmentChanged;
import fr.quatrevieux.araknemu.game.player.inventory.slot.WeaponSlot;
import fr.quatrevieux.araknemu.network.game.out.job.JobError;
import fr.quatrevieux.araknemu.network.game.out.job.JobToolEquipped;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import fr.quatrevieux.araknemu.network.game.out.object.InventoryWeight;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JobServiceTest extends GameBaseCase {
    private JobService service;
    private PlayerJobRepository repository;
    private GamePlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        player = gamePlayer(true);
        dataSet.pushJobSkill(new JobSkill(6, 2, 303, 1));
        dataSet.pushJobSkill(new JobSkill(10, 2, 460, 30));
        dataSet.pushJobSkill(new JobSkill(11, 16, 0, 1));
        dataSet.pushJobTool(new JobTool(2, 2416));
        dataSet.pushItemTemplates().pushItemSets();

        service = new JobService(container.get(PlayerJobRepository.class), container.get(JobSkillRepository.class), container.get(JobToolRepository.class));
        repository = container.get(PlayerJobRepository.class);
        requestStack.clear();
    }

    @Test
    void learn() {
        GameJob job = service.learn(player, Job.LUMBERJACK);

        assertEquals(Job.LUMBERJACK, job.job());
        assertEquals(1, job.level());
        assertTrue(player.jobs().has(Job.LUMBERJACK));
        assertTrue(repository.has(new PlayerJob(player.id(), 2)));

        requestStack.assertAll(
            "JS|2;6~1~2~0~12000",
            "JX|2;1;0;0;50",
            "JO0|0|2",
            Information.jobLearned(2)
        );
    }

    @Test
    void learnCraftJob() {
        service.learn(player, Job.JEWELLER);

        requestStack.assertAll(
            "JS|16;11~2~0~0~50",
            "JX|16;1;0;0;50",
            "JO0|0|2",
            Information.jobLearned(16)
        );
    }

    @Test
    void learnAlreadyLearned() {
        service.learn(player, Job.LUMBERJACK);

        JobException e = assertThrows(JobException.class, () -> service.learn(player, Job.LUMBERJACK));
        assertEquals(JobError.alreadyLearned().toString(), e.error().toString());
    }

    @Test
    void learnWhenPreviousJobLevelTooLow() {
        GameJob job = service.learn(player, Job.LUMBERJACK);
        service.addExperience(player, job, JobExperience.min(29));

        JobException e = assertThrows(JobException.class, () -> service.learn(player, Job.MINER));
        assertEquals(JobError.levelTooLow(30).toString(), e.error().toString());
        assertFalse(player.jobs().has(Job.MINER));

        service.addExperience(player, job, JobExperience.min(30) - job.experience());
        service.learn(player, Job.MINER);
        assertTrue(player.jobs().has(Job.MINER));
    }

    @Test
    void learnTooManyJobs() {
        for (Job job : new Job[] {Job.LUMBERJACK, Job.MINER, Job.FARMER}) {
            service.addExperience(player, service.learn(player, job), JobExperience.min(30));
        }

        JobException e = assertThrows(JobException.class, () -> service.learn(player, Job.BAKER));
        assertEquals(JobError.tooManyJobs().toString(), e.error().toString());
    }

    @Test
    void learnSpecialization() {
        JobException e = assertThrows(JobException.class, () -> service.learn(player, Job.JEWELMAGUS));
        assertEquals(JobError.cantLearn(63).toString(), e.error().toString());

        GameJob jeweller = service.learn(player, Job.JEWELLER);
        service.addExperience(player, jeweller, JobExperience.min(64));

        assertThrows(JobException.class, () -> service.learn(player, Job.JEWELMAGUS));

        service.addExperience(player, jeweller, JobExperience.min(65) - jeweller.experience());
        service.learn(player, Job.JEWELMAGUS);

        assertTrue(player.jobs().has(Job.JEWELMAGUS));
        assertEquals(1, player.jobs().specializations().size());
    }

    @Test
    void specializationsDoNotCountAsBaseJobs() {
        GameJob jeweller = service.learn(player, Job.JEWELLER);
        service.addExperience(player, jeweller, JobExperience.min(65));
        service.learn(player, Job.JEWELMAGUS);

        // The specialization is level 1, but it does not block the learning of a base job
        service.learn(player, Job.MINER);
        assertTrue(player.jobs().has(Job.MINER));
    }

    @Test
    void forget() {
        service.learn(player, Job.LUMBERJACK);
        requestStack.clear();

        service.forget(player, Job.LUMBERJACK);

        assertFalse(player.jobs().has(Job.LUMBERJACK));
        assertFalse(repository.has(new PlayerJob(player.id(), 2)));
        requestStack.assertAll("JR2", new InventoryWeight(player));
    }

    @Test
    void forgetNotLearned() {
        JobException e = assertThrows(JobException.class, () -> service.forget(player, Job.LUMBERJACK));
        assertEquals(JobError.cantForget(2).toString(), e.error().toString());
    }

    @Test
    void addExperienceWithoutLevelUp() {
        GameJob job = service.learn(player, Job.LUMBERJACK);
        requestStack.clear();

        assertEquals(0, service.addExperience(player, job, 10));

        assertEquals(10, repository.get(new PlayerJob(player.id(), 2)).experience());
        requestStack.assertAll("JX|2;1;0;10;50");
    }

    @Test
    void addExperienceWithLevelUp() {
        GameJob job = service.learn(player, Job.LUMBERJACK);
        int pods = player.properties().characteristics().pods();
        requestStack.clear();

        assertEquals(29, service.addExperience(player, job, JobExperience.min(30)));

        assertEquals(30, job.level());
        assertEquals(pods + 29 * 5, player.properties().characteristics().pods());
        requestStack.assertAll(
            "JS|2;6~1~8~0~9071,10~1~2~0~9071",
            "JX|2;30;19242;19242;20672",
            "JN2|30",
            new InventoryWeight(player)
        );
    }

    @Test
    void gainExperienceWithDefaultRate() {
        GameJob job = service.learn(player, Job.LUMBERJACK);
        requestStack.clear();

        assertEquals(0, service.gainExperience(player, job, 10));

        assertEquals(10, repository.get(new PlayerJob(player.id(), 2)).experience());
        requestStack.assertAll("JX|2;1;0;10;50");
    }

    @Test
    void gainExperienceShouldApplyTheRate() {
        service = new JobService(container.get(PlayerJobRepository.class), container.get(JobSkillRepository.class), container.get(JobToolRepository.class), 2.5);

        GameJob job = service.learn(player, Job.LUMBERJACK);
        requestStack.clear();

        assertEquals(0, service.gainExperience(player, job, 10));
        assertEquals(25, repository.get(new PlayerJob(player.id(), 2)).experience());

        // The admin experience is not multiplied
        service.addExperience(player, job, 10);
        assertEquals(35, repository.get(new PlayerJob(player.id(), 2)).experience());
    }

    @Test
    void loadAndSendOnGameJoined() throws Exception {
        GamePlayer other = makeSimpleGamePlayer(10);
        repository.add(new PlayerJob(10, 2, 2000));
        repository.add(new PlayerJob(10, 999, 2000));

        container.get(JobService.class).listeners()[0].on(new PlayerLoaded(other));

        assertEquals(1, other.jobs().all().size());
        assertEquals(10, other.jobs().get(Job.LUMBERJACK).level());
    }

    @Test
    void sendJobsOnGameJoined() {
        service.learn(player, Job.LUMBERJACK);
        requestStack.clear();

        new SendJobs(player, service).on(new GameJoined());

        requestStack.assertAll("JS|2;6~1~2~0~12000", "JX|2;1;0;0;50", "JO0|0|2");
    }

    @Test
    void sendJobsOnGameJoinedWithoutJobs() {
        new SendJobs(player, service).on(new GameJoined());

        requestStack.assertEmpty();
    }

    private InventoryEntry equipTool() throws Exception {
        InventoryEntry entry = player.inventory().add(container.get(ItemService.class).create(2416));
        entry.move(WeaponSlot.SLOT_ID, 1);
        requestStack.clear();

        return entry;
    }

    @Test
    void harvestSkills() {
        assertEquals(
            Arrays.asList(6, 10),
            service.harvestSkills().stream().map(JobSkill::id).sorted().collect(Collectors.toList())
        );
    }

    @Test
    void toolJob() {
        assertNull(service.toolJob(player, 2416));

        GameJob job = service.learn(player, Job.LUMBERJACK);

        assertSame(job, service.toolJob(player, 2416));
        assertNull(service.toolJob(player, 2411));
    }

    @Test
    void currentJob() throws Exception {
        GameJob job = service.learn(player, Job.LUMBERJACK);

        assertNull(service.currentJob(player));

        equipTool();
        assertSame(job, service.currentJob(player));
    }

    @Test
    void learnWithToolEquipped() throws Exception {
        equipTool();
        service.learn(player, Job.LUMBERJACK);

        requestStack.assertLast("OT2");
    }

    @Test
    void learnOtherJobWithToolEquipped() throws Exception {
        equipTool();
        service.learn(player, Job.MINER);

        requestStack.assertNotContainsPrefix("OT");
    }

    @Test
    void forgetJobOfEquippedTool() throws Exception {
        service.learn(player, Job.LUMBERJACK);
        equipTool();
        service.forget(player, Job.LUMBERJACK);

        requestStack.assertLast("OT");
    }

    @Test
    void sendJobsWithToolEquipped() throws Exception {
        service.learn(player, Job.LUMBERJACK);
        equipTool();

        new SendJobs(player, service).on(new GameJoined());

        requestStack.assertAll("JS|2;6~1~2~0~12000", "JX|2;1;0;0;50", "JO0|0|2", "OT2");
    }

    @Test
    void sendJobToolOnEquipmentChanged() throws Exception {
        service.learn(player, Job.LUMBERJACK);
        InventoryEntry entry = equipTool();
        SendJobTool listener = new SendJobTool(player, service);

        listener.on(new EquipmentChanged(entry, WeaponSlot.SLOT_ID, true));
        requestStack.assertLast("OT2");

        listener.on(new EquipmentChanged(entry, WeaponSlot.SLOT_ID, false));
        requestStack.assertLast("OT");

        requestStack.clear();
        listener.on(new EquipmentChanged(entry, 0, true));
        requestStack.assertEmpty();
    }

    @Test
    void jobToolEquippedPacket() {
        assertEquals("OT", new JobToolEquipped(null).toString());
        assertEquals("OT2", new JobToolEquipped(service.learn(player, Job.LUMBERJACK)).toString());
    }
}
