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
import fr.quatrevieux.araknemu.data.world.entity.job.CraftRecipe;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqlCraftRecipeRepositoryTest extends GameBaseCase {
    private SqlCraftRecipeRepository repository;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        Map<Integer, Integer> ingredients = new LinkedHashMap<>();
        ingredients.put(303, 2);
        ingredients.put(473, 1);

        dataSet.pushCraftRecipe(new CraftRecipe(101, 459, ingredients));
        dataSet.pushCraftRecipe(new CraftRecipe(11, 100, Collections.singletonMap(312, 1)));

        repository = new SqlCraftRecipeRepository(
            new ConnectionPoolExecutor(app.database().get("game"))
        );
    }

    @Test
    void get() {
        CraftRecipe recipe = repository.get(new CraftRecipe(101, 459, Collections.emptyMap()));

        assertEquals(101, recipe.skillId());
        assertEquals(459, recipe.itemTemplateId());
        assertEquals(2, recipe.ingredients().size());
        assertEquals(2, recipe.ingredients().get(303));
        assertEquals(1, recipe.ingredients().get(473));
    }

    @Test
    void getNotFound() {
        assertThrows(EntityNotFoundException.class, () -> repository.get(new CraftRecipe(101, 404, Collections.emptyMap())));
    }

    @Test
    void has() {
        assertTrue(repository.has(new CraftRecipe(11, 100, Collections.emptyMap())));
        assertFalse(repository.has(new CraftRecipe(12, 100, Collections.emptyMap())));
    }

    @Test
    void all() {
        assertEquals(2, repository.all().size());
    }
}
