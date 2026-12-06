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

package fr.quatrevieux.araknemu.data.world.repository.implementation.sql;

import fr.quatrevieux.araknemu.core.dbal.executor.ConnectionPoolExecutor;
import fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException;
import fr.quatrevieux.araknemu.data.world.entity.job.JobTool;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqlJobToolRepositoryTest extends GameBaseCase {
    private SqlJobToolRepository repository;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushJobTool(new JobTool(2, 454));
        dataSet.pushJobTool(new JobTool(2, 8539));
        dataSet.pushJobTool(new JobTool(24, 497));

        repository = new SqlJobToolRepository(
            new ConnectionPoolExecutor(app.database().get("game"))
        );
    }

    @Test
    void get() {
        JobTool tool = repository.get(new JobTool(2, 454));

        assertEquals(2, tool.jobId());
        assertEquals(454, tool.itemTemplateId());
    }

    @Test
    void getNotFound() {
        assertThrows(EntityNotFoundException.class, () -> repository.get(new JobTool(24, 454)));
    }

    @Test
    void has() {
        assertTrue(repository.has(new JobTool(24, 497)));
        assertFalse(repository.has(new JobTool(2, 497)));
    }

    @Test
    void all() {
        assertEquals(3, repository.all().size());
    }
}
