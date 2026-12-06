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
import fr.quatrevieux.araknemu.data.world.entity.job.JobSkill;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqlJobSkillRepositoryTest extends GameBaseCase {
    private SqlJobSkillRepository repository;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushJobSkill(new JobSkill(6, 2, 303, 1));
        dataSet.pushJobSkill(new JobSkill(11, 16, 0, 1));

        repository = new SqlJobSkillRepository(
            new ConnectionPoolExecutor(app.database().get("game"))
        );
    }

    @Test
    void get() {
        JobSkill skill = repository.get(new JobSkill(6, 0, 0, 1));

        assertEquals(6, skill.id());
        assertEquals(2, skill.jobId());
        assertEquals(303, skill.harvestedItemId());
        assertEquals(1, skill.minLevel());
        assertTrue(skill.harvest());
        assertFalse(repository.get(new JobSkill(11, 0, 0, 1)).harvest());
    }

    @Test
    void getNotFound() {
        assertThrows(EntityNotFoundException.class, () -> repository.get(new JobSkill(404, 0, 0, 1)));
    }

    @Test
    void has() {
        assertTrue(repository.has(new JobSkill(6, 0, 0, 1)));
        assertFalse(repository.has(new JobSkill(404, 0, 0, 1)));
    }

    @Test
    void all() {
        assertEquals(2, repository.all().size());
    }
}
