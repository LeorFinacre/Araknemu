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
import fr.quatrevieux.araknemu.data.world.entity.environment.InteractiveObjectTemplate;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collection;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqlInteractiveObjectTemplateRepositoryTest extends GameBaseCase {
    private SqlInteractiveObjectTemplateRepository repository;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        repository = new SqlInteractiveObjectTemplateRepository(
            new ConnectionPoolExecutor(app.database().get("game"))
        );

        dataSet.use(InteractiveObjectTemplate.class);
    }

    @Test
    void getNotFound() {
        assertThrows(EntityNotFoundException.class, () -> repository.get(new InteractiveObjectTemplate(404, "", new int[0], 0, 0, 0)));
    }

    @Test
    void getFound() throws Exception {
        dataSet.pushInteractiveObject(new InteractiveObjectTemplate(7045, "Levier", new int[] {179, 180}, 1000, 0, 2));

        InteractiveObjectTemplate template = repository.get(new InteractiveObjectTemplate(7045, "", new int[0], 0, 0, 0));

        assertEquals(7045, template.id());
        assertEquals("Levier", template.name());
        assertArrayEquals(new int[] {179, 180}, template.skills());
        assertEquals(1000, template.duration());
        assertEquals(0, template.respawn());
        assertEquals(0, template.respawnMax());
        assertEquals(2, template.animation());
    }

    @Test
    void getWithRespawnRange() throws Exception {
        dataSet.pushInteractiveObject(new InteractiveObjectTemplate(7500, "Frêne", new int[] {6}, 0, 180000, 480000, 4));

        InteractiveObjectTemplate template = repository.get(new InteractiveObjectTemplate(7500, "", new int[0], 0, 0, 0));

        assertEquals(180000, template.respawn());
        assertEquals(480000, template.respawnMax());
    }

    @Test
    void has() throws Exception {
        dataSet.pushWellTemplate();

        assertTrue(repository.has(new InteractiveObjectTemplate(7519, "", new int[0], 0, 0, 0)));
        assertFalse(repository.has(new InteractiveObjectTemplate(404, "", new int[0], 0, 0, 0)));
    }

    @Test
    void all() throws Exception {
        dataSet.pushWellTemplate();
        dataSet.pushInteractiveObject(new InteractiveObjectTemplate(7045, "Levier", new int[] {179}, 1000, 0, 2));

        Collection<InteractiveObjectTemplate> templates = repository.all();

        assertCount(2, templates);
    }
}
