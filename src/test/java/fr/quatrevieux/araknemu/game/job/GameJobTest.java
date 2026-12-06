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
import fr.quatrevieux.araknemu.data.world.entity.job.JobSkill;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GameJobTest {
    private GameJob job(long experience) {
        return new GameJob(Job.LUMBERJACK, new PlayerJob(1, 2, experience), Arrays.asList(
            new JobSkill(6, 2, 303, 1),
            new JobSkill(10, 2, 460, 30)
        ));
    }

    @Test
    void getters() {
        GameJob job = job(2000);

        assertEquals(Job.LUMBERJACK, job.job());
        assertEquals(10, job.level());
        assertEquals(2000, job.experience());
    }

    @Test
    void addExperience() {
        GameJob job = job(0);

        assertEquals(0, job.addExperience(10));
        assertEquals(10, job.experience());
        assertEquals(1, job.level());

        assertEquals(2, job.addExperience(130));
        assertEquals(140, job.experience());
        assertEquals(3, job.level());
        assertEquals(140, job.entity().experience());
    }

    @Test
    void addExperienceShouldNotExceedMaxLevel() {
        GameJob job = job(581000);

        assertEquals(1, job.addExperience(100000));
        assertEquals(581687, job.experience());
        assertEquals(100, job.level());
        assertEquals(0, job.addExperience(100));
        assertEquals(581687, job.experience());
    }

    @Test
    void skills() {
        assertEquals(Collections.singletonList(6), job(0).skills().stream().map(JobSkill::id).collect(java.util.stream.Collectors.toList()));
        assertEquals(Arrays.asList(6, 10), job(19242).skills().stream().map(JobSkill::id).collect(java.util.stream.Collectors.toList()));
    }

    @Test
    void craftSlots() {
        assertEquals(2, job(0).craftSlots());
        assertEquals(2, job(JobExperience.min(9)).craftSlots());
        assertEquals(3, job(JobExperience.min(10)).craftSlots());
        assertEquals(4, job(JobExperience.min(20)).craftSlots());
        assertEquals(4, job(JobExperience.min(39)).craftSlots());
        assertEquals(5, job(JobExperience.min(40)).craftSlots());
        assertEquals(6, job(JobExperience.min(60)).craftSlots());
        assertEquals(7, job(JobExperience.min(80)).craftSlots());
        assertEquals(7, job(JobExperience.min(99)).craftSlots());
        assertEquals(8, job(JobExperience.min(100)).craftSlots());
    }

    @Test
    void craftSuccessChance() {
        assertEquals(50, job(0).craftSuccessChance());
        assertEquals(54, job(JobExperience.min(10)).craftSuccessChance());
        assertEquals(74, job(JobExperience.min(50)).craftSuccessChance());
        assertEquals(99, job(JobExperience.min(100)).craftSuccessChance());
    }

    @Test
    void harvestQuantity() {
        JobSkill ash = new JobSkill(6, 2, 303, 1);
        JobSkill oak = new JobSkill(10, 2, 460, 30);

        assertEquals(1, job(0).minHarvestQuantity(ash));
        assertEquals(2, job(0).maxHarvestQuantity(ash));
        assertEquals(3, job(JobExperience.min(5)).maxHarvestQuantity(ash));
        assertEquals(21, job(JobExperience.min(95)).maxHarvestQuantity(ash));
        assertEquals(6, job(JobExperience.min(100)).minHarvestQuantity(ash));
        assertEquals(27, job(JobExperience.min(100)).maxHarvestQuantity(ash));

        assertEquals(1, job(JobExperience.min(30)).minHarvestQuantity(oak));
        assertEquals(2, job(JobExperience.min(30)).maxHarvestQuantity(oak));
        assertEquals(4, job(JobExperience.min(40)).maxHarvestQuantity(oak));
        assertEquals(6, job(JobExperience.min(100)).minHarvestQuantity(oak));
        assertEquals(21, job(JobExperience.min(100)).maxHarvestQuantity(oak));

        JobSkill sacredBamboo = new JobSkill(158, 2, 7014, 100);
        assertEquals(6, job(JobExperience.min(100)).minHarvestQuantity(sacredBamboo));
        assertEquals(8, job(JobExperience.min(100)).maxHarvestQuantity(sacredBamboo));
        assertEquals(9, job(JobExperience.min(100)).maxHarvestQuantity(new JobSkill(35, 2, 7013, 90)));
    }

    @Test
    void harvestQuantityFisherman() {
        GameJob job = new GameJob(Job.FISHERMAN, new PlayerJob(1, 36, JobExperience.min(100)), Arrays.asList());
        JobSkill skill = new JobSkill(124, 36, 1782, 1);

        assertEquals(1, job.minHarvestQuantity(skill));
        assertEquals(1, job.maxHarvestQuantity(skill));
    }

    @Test
    void harvestExperience() {
        assertEquals(10, job(0).harvestExperience(new JobSkill(6, 2, 303, 1)));
        assertEquals(25, job(0).harvestExperience(new JobSkill(10, 2, 460, 30)));
        assertEquals(55, job(0).harvestExperience(new JobSkill(35, 2, 1, 90)));
    }

    @Test
    void harvestDuration() {
        assertEquals(12000, job(0).harvestDuration());
        assertEquals(7051, job(JobExperience.min(50)).harvestDuration());
        assertEquals(2000, job(JobExperience.min(100)).harvestDuration());
    }

    @Test
    void craftSuccessChanceByIngredients() {
        assertEquals(50, job(0).craftSuccessChance(1));
        assertEquals(50, job(0).craftSuccessChance(2));
        assertEquals(100, job(JobExperience.min(40)).craftSuccessChance(3));
        assertEquals(69, job(JobExperience.min(40)).craftSuccessChance(4));
        assertEquals(69, job(JobExperience.min(40)).craftSuccessChance(5));
        assertEquals(100, job(JobExperience.min(100)).craftSuccessChance(6));
        assertEquals(99, job(JobExperience.min(100)).craftSuccessChance(8));
    }

    @Test
    void craftExperience() {
        assertEquals(1, job(0).craftExperience(1));
        assertEquals(10, job(0).craftExperience(2));
        assertEquals(0, job(0).craftExperience(3));
        assertEquals(0, job(JobExperience.min(10)).craftExperience(1));
        assertEquals(25, job(JobExperience.min(10)).craftExperience(3));
        assertEquals(10, job(JobExperience.min(59)).craftExperience(2));
        assertEquals(0, job(JobExperience.min(60)).craftExperience(2));
        assertEquals(50, job(JobExperience.min(20)).craftExperience(4));
        assertEquals(100, job(JobExperience.min(40)).craftExperience(5));
        assertEquals(250, job(JobExperience.min(60)).craftExperience(6));
        assertEquals(500, job(JobExperience.min(80)).craftExperience(7));
        assertEquals(0, job(JobExperience.min(80)).craftExperience(3));
        assertEquals(0, job(JobExperience.min(100)).craftExperience(8));
        assertEquals(0, job(JobExperience.min(99)).craftExperience(8));
    }

    @Test
    void podsBonus() {
        assertEquals(5, job(0).podsBonus());
        assertEquals(50, job(JobExperience.min(10)).podsBonus());
        assertEquals(500 + 1000, job(JobExperience.min(100)).podsBonus());
    }
}
