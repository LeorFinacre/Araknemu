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
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerJobsTest {
    @Test
    void addGetRemove() {
        PlayerJobs jobs = new PlayerJobs();
        GameJob job = new GameJob(Job.MINER, new PlayerJob(1, 24), Collections.emptyList());

        assertFalse(jobs.has(Job.MINER));
        assertNull(jobs.get(Job.MINER));
        assertTrue(jobs.all().isEmpty());

        jobs.add(job);

        assertTrue(jobs.has(Job.MINER));
        assertSame(job, jobs.get(Job.MINER));
        assertEquals(1, jobs.all().size());

        assertSame(job, jobs.remove(Job.MINER));
        assertFalse(jobs.has(Job.MINER));
        assertNull(jobs.remove(Job.MINER));
    }

    @Test
    void indexShouldKeepTheOrderOfTheClient() {
        PlayerJobs jobs = new PlayerJobs();
        GameJob miner = new GameJob(Job.MINER, new PlayerJob(1, 24), Collections.emptyList());
        GameJob jeweller = new GameJob(Job.JEWELLER, new PlayerJob(1, 16), Collections.emptyList());
        GameJob lumberjack = new GameJob(Job.LUMBERJACK, new PlayerJob(1, 2), Collections.emptyList());

        jobs.add(miner);
        jobs.add(jeweller);
        jobs.add(lumberjack);

        assertEquals(0, jobs.index(miner));
        assertEquals(2, jobs.index(lumberjack));
        assertSame(jeweller, jobs.byIndex(1));
        assertNull(jobs.byIndex(3));
        assertNull(jobs.byIndex(-1));

        jobs.remove(Job.JEWELLER);

        assertEquals(1, jobs.index(lumberjack));
        assertEquals(-1, jobs.index(jeweller));
    }

    @Test
    void baseAndSpecializations() {
        PlayerJobs jobs = new PlayerJobs();
        GameJob miner = new GameJob(Job.MINER, new PlayerJob(1, 24), Collections.emptyList());
        GameJob jeweller = new GameJob(Job.JEWELLER, new PlayerJob(1, 16), Collections.emptyList());
        GameJob jewelmagus = new GameJob(Job.JEWELMAGUS, new PlayerJob(1, 63), Collections.emptyList());

        jobs.add(miner);
        jobs.add(jeweller);
        jobs.add(jewelmagus);

        assertEquals(2, jobs.base().size());
        assertTrue(jobs.base().contains(miner));
        assertTrue(jobs.base().contains(jeweller));
        assertEquals(Collections.singletonList(jewelmagus), jobs.specializations());
    }

    @Test
    void podsBonus() {
        PlayerJobs jobs = new PlayerJobs();

        assertEquals(0, jobs.podsBonus());

        jobs.add(new GameJob(Job.MINER, new PlayerJob(1, 24, JobExperience.min(10)), Collections.emptyList()));
        jobs.add(new GameJob(Job.JEWELLER, new PlayerJob(1, 16, JobExperience.max()), Collections.emptyList()));

        assertEquals(50 + 1500, jobs.podsBonus());
    }
}
