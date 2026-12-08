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

package fr.quatrevieux.araknemu.game.admin.player;

import fr.quatrevieux.araknemu.data.constant.Job;
import fr.quatrevieux.araknemu.game.admin.CommandTestCase;
import fr.quatrevieux.araknemu.game.job.JobService;
import fr.quatrevieux.araknemu.network.game.out.job.JobError;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JobsTest extends CommandTestCase {
    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        command = new Jobs(gamePlayer(true), container.get(JobService.class));
    }

    @Test
    void listWithoutJobs() throws Exception {
        execute("job");

        assertInfo("The player has no job");
    }

    @Test
    void learnAndList() throws Exception {
        execute("job", "learn", "2");
        assertSuccess("The job LUMBERJACK is learned");
        assertTrue(gamePlayer().jobs().has(Job.LUMBERJACK));

        performer.logs.clear();
        execute("job", "list");
        assertInfo("LUMBERJACK (2) : level 1 (0 xp)");
    }

    @Test
    void learnError() throws Exception {
        execute("job", "learn", "2");
        performer.logs.clear();
        execute("job", "learn", "2");

        assertError("Cannot perform the action: " + JobError.alreadyLearned());
    }

    @Test
    void invalidJob() throws Exception {
        execute("job", "learn", "1");

        assertError("Invalid job 1");
    }

    @Test
    void forget() throws Exception {
        execute("job", "learn", "2");
        execute("job", "forget", "2");

        assertFalse(gamePlayer().jobs().has(Job.LUMBERJACK));
    }

    @Test
    void xp() throws Exception {
        execute("job", "learn", "2");
        performer.logs.clear();
        execute("job", "xp", "2", "2000");

        assertSuccess("The job LUMBERJACK is now level 10 (2000 xp)");
        assertEquals(10, gamePlayer().jobs().get(Job.LUMBERJACK).level());
    }

    @Test
    void xpNotLearned() throws Exception {
        execute("job", "xp", "2", "2000");

        assertError("The job LUMBERJACK is not learned");
    }

    @Test
    void level() throws Exception {
        execute("job", "learn", "2");
        performer.logs.clear();
        execute("job", "level", "2", "65");

        assertSuccess("The job LUMBERJACK is now level 65 (125671 xp)");
    }

    @Test
    void levelInvalid() throws Exception {
        execute("job", "learn", "2");
        performer.logs.clear();
        execute("job", "level", "2", "101");

        assertError("The level must be between 1 and 100");
    }
}
