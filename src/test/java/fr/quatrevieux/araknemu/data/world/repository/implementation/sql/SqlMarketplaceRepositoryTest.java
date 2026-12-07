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
import fr.quatrevieux.araknemu.data.world.entity.environment.npc.Marketplace;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqlMarketplaceRepositoryTest extends GameBaseCase {
    private SqlMarketplaceRepository repository;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        repository = new SqlMarketplaceRepository(
            new ConnectionPoolExecutor(app.database().get("game"))
        );

        dataSet.pushMarketplace(new Marketplace(546, new int[] {15, 35, 36}, 5, 20, 5, 72));
        dataSet.pushMarketplace(new Marketplace(574, new int[] {1, 9}, 2.5, 200, 20, 336));
    }

    @Test
    void getNotFound() {
        assertThrows(EntityNotFoundException.class, () -> repository.get(new Marketplace(404, new int[0], 0, 1, 0, 1)));
    }

    @Test
    void getFound() {
        Marketplace marketplace = repository.get(new Marketplace(546, new int[0], 0, 1, 0, 1));

        assertEquals(546, marketplace.npcTemplateId());
        assertArrayEquals(new int[] {15, 35, 36}, marketplace.itemTypes());
        assertEquals(5, marketplace.tax());
        assertEquals(20, marketplace.maxLevel());
        assertEquals(5, marketplace.maxItems());
        assertEquals(72, marketplace.sellDuration());
    }

    @Test
    void has() {
        assertTrue(repository.has(new Marketplace(546, new int[0], 0, 1, 0, 1)));
        assertFalse(repository.has(new Marketplace(404, new int[0], 0, 1, 0, 1)));
    }

    @Test
    void all() {
        List<Marketplace> marketplaces = new ArrayList<>(repository.all());

        assertEquals(2, marketplaces.size());
        assertEquals(546, marketplaces.get(0).npcTemplateId());
        assertEquals(574, marketplaces.get(1).npcTemplateId());
        assertEquals(2.5, marketplaces.get(1).tax());
    }
}
