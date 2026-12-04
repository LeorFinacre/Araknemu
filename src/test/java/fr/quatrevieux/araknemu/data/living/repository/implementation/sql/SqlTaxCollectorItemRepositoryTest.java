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

import fr.quatrevieux.araknemu.DatabaseTestCase;
import fr.quatrevieux.araknemu.core.dbal.executor.ConnectionPoolExecutor;
import fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException;
import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.living.entity.guild.TaxCollector;
import fr.quatrevieux.araknemu.data.living.entity.guild.TaxCollectorItem;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.data.world.transformer.ItemEffectsTransformer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.Collections;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqlTaxCollectorItemRepositoryTest extends DatabaseTestCase {
    private SqlTaxCollectorItemRepository repository;

    @BeforeEach
    @Override
    public void setUp() throws Exception {
        super.setUp();

        repository = new SqlTaxCollectorItemRepository(new ConnectionPoolExecutor(connection), new ItemEffectsTransformer());
        repository.initialize();
    }

    @AfterEach
    void tearDown() throws SQLException {
        repository.destroy();
    }

    @Test
    void getNotFound() {
        assertThrows(EntityNotFoundException.class, () -> repository.get(new TaxCollectorItem(1, 2, 0, null, 0)));
    }

    @Test
    void addAndGet() {
        repository.add(new TaxCollectorItem(1, 5, 2411, Arrays.asList(new ItemTemplateEffectEntry(Effect.ADD_INTELLIGENCE, 2, 0, 0, "")), 3));

        TaxCollectorItem item = repository.get(new TaxCollectorItem(1, 5, 0, null, 0));

        assertEquals(1, item.taxCollectorId());
        assertEquals(5, item.entryId());
        assertEquals(2411, item.itemTemplateId());
        assertEquals(1, item.effects().size());
        assertEquals(Effect.ADD_INTELLIGENCE, item.effects().get(0).effect());
        assertEquals(2, item.effects().get(0).min());
        assertEquals(3, item.quantity());
        assertTrue(repository.has(item));
        assertFalse(repository.has(new TaxCollectorItem(2, 5, 0, null, 0)));
    }

    @Test
    void update() {
        TaxCollectorItem item = repository.add(new TaxCollectorItem(1, 5, 2411, Collections.emptyList(), 3));

        item.setQuantity(8);
        repository.update(item);

        assertEquals(8, repository.get(item).quantity());
        assertThrows(EntityNotFoundException.class, () -> repository.update(new TaxCollectorItem(1, 6, 2411, Collections.emptyList(), 3)));
    }

    @Test
    void delete() {
        TaxCollectorItem item = repository.add(new TaxCollectorItem(1, 5, 2411, Collections.emptyList(), 3));

        repository.delete(item);

        assertFalse(repository.has(item));
        assertThrows(EntityNotFoundException.class, () -> repository.delete(item));
    }

    @Test
    void byTaxCollectorAndDeleteByTaxCollector() {
        repository.add(new TaxCollectorItem(1, 5, 2411, Collections.emptyList(), 3));
        repository.add(new TaxCollectorItem(1, 6, 2422, Collections.emptyList(), 1));
        repository.add(new TaxCollectorItem(2, 1, 2433, Collections.emptyList(), 1));

        assertEquals("5,6", repository.byTaxCollector(new TaxCollector(1)).stream().map(i -> Integer.toString(i.entryId())).sorted().collect(Collectors.joining(",")));

        repository.deleteByTaxCollector(new TaxCollector(1));

        assertTrue(repository.byTaxCollector(new TaxCollector(1)).isEmpty());
        assertEquals(1, repository.byTaxCollector(new TaxCollector(2)).size());
    }
}
