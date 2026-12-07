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

package fr.quatrevieux.araknemu.data.living.repository.implementation.sql;

import fr.quatrevieux.araknemu.core.dbal.executor.ConnectionPoolExecutor;
import fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException;
import fr.quatrevieux.araknemu.data.living.entity.player.PlayerJob;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqlPlayerJobRepositoryTest extends GameBaseCase {
    private SqlPlayerJobRepository repository;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.use(PlayerJob.class);

        repository = new SqlPlayerJobRepository(
            new ConnectionPoolExecutor(app.database().get("game"))
        );
    }

    @Test
    void getNotFound() {
        assertThrows(EntityNotFoundException.class, () -> repository.get(new PlayerJob(1, 2)));
    }

    @Test
    void addAndGet() {
        repository.add(new PlayerJob(1, 2, 150));

        PlayerJob job = repository.get(new PlayerJob(1, 2));

        assertEquals(1, job.playerId());
        assertEquals(2, job.jobId());
        assertEquals(150, job.experience());
        assertEquals(0, job.options());
        assertEquals(2, job.minSlots());

        repository.add(new PlayerJob(1, 2, 150, 5, 4));
        job = repository.get(new PlayerJob(1, 2));

        assertEquals(5, job.options());
        assertEquals(4, job.minSlots());
    }

    @Test
    void addShouldReplace() {
        PlayerJob job = repository.add(new PlayerJob(1, 2, 150));
        job.setExperience(500);
        repository.add(job);

        assertEquals(500, repository.get(new PlayerJob(1, 2)).experience());
    }

    @Test
    void has() {
        repository.add(new PlayerJob(1, 2, 150));

        assertTrue(repository.has(new PlayerJob(1, 2)));
        assertFalse(repository.has(new PlayerJob(1, 24)));
        assertFalse(repository.has(new PlayerJob(2, 2)));
    }

    @Test
    void delete() {
        PlayerJob job = repository.add(new PlayerJob(1, 2, 150));

        repository.delete(job);

        assertFalse(repository.has(job));
        assertThrows(EntityNotFoundException.class, () -> repository.delete(job));
    }

    @Test
    void byPlayer() {
        repository.add(new PlayerJob(1, 2, 150));
        repository.add(new PlayerJob(1, 24, 0));
        repository.add(new PlayerJob(2, 2, 10));

        Collection<PlayerJob> jobs = repository.byPlayer(1);

        assertEquals(2, jobs.size());
        assertTrue(repository.byPlayer(5).isEmpty());
    }
}
