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
import fr.quatrevieux.araknemu.data.living.entity.marketplace.MarketplaceItem;
import fr.quatrevieux.araknemu.data.living.transformer.InstantTransformer;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.data.world.transformer.ItemEffectsTransformer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqlMarketplaceItemRepositoryTest extends DatabaseTestCase {
    private SqlMarketplaceItemRepository repository;

    @BeforeEach
    @Override
    public void setUp() throws Exception {
        super.setUp();

        repository = new SqlMarketplaceItemRepository(new ConnectionPoolExecutor(connection), new ItemEffectsTransformer(), new InstantTransformer());
        repository.initialize();
    }

    @AfterEach
    void tearDown() throws SQLException {
        repository.destroy();
    }

    @Test
    void addAndGet() {
        Instant date = Instant.parse("2026-12-07T10:15:30Z");
        MarketplaceItem item = repository.add(new MarketplaceItem(546, 3, 1, 2422, Arrays.asList(new ItemTemplateEffectEntry(Effect.ADD_VITALITY, 10, 0, 0, "")), 1, 1500, date));

        assertTrue(item.id() > 0);

        MarketplaceItem loaded = repository.get(item);

        assertEquals(item.id(), loaded.id());
        assertEquals(546, loaded.marketplaceId());
        assertEquals(3, loaded.accountId());
        assertEquals(1, loaded.serverId());
        assertEquals(2422, loaded.itemTemplateId());
        assertEquals(1, loaded.effects().size());
        assertEquals(Effect.ADD_VITALITY, loaded.effects().get(0).effect());
        assertEquals(10, loaded.effects().get(0).min());
        assertEquals(1, loaded.quantity());
        assertEquals(1500, loaded.price());
        assertEquals(date, loaded.listedAt());
        assertEquals(MarketplaceItem.State.ON_SALE, loaded.state());
    }

    @Test
    void getNotFound() {
        assertThrows(EntityNotFoundException.class, () -> repository.get(new MarketplaceItem(404, 546, 3, 1, 284, Collections.emptyList(), 1, 10, Instant.now(), MarketplaceItem.State.ON_SALE)));
    }

    @Test
    void has() {
        MarketplaceItem item = repository.add(new MarketplaceItem(546, 3, 1, 284, Collections.emptyList(), 10, 100, Instant.now()));

        assertTrue(repository.has(item));
        assertFalse(repository.has(item.withId(404)));
    }

    @Test
    void updateState() {
        MarketplaceItem item = repository.add(new MarketplaceItem(546, 3, 1, 284, Collections.emptyList(), 10, 100, Instant.now()));

        item.setState(MarketplaceItem.State.SOLD);
        repository.update(item);

        assertEquals(MarketplaceItem.State.SOLD, repository.get(item).state());
        assertThrows(EntityNotFoundException.class, () -> repository.update(item.withId(404)));
    }

    @Test
    void delete() {
        MarketplaceItem item = repository.add(new MarketplaceItem(546, 3, 1, 284, Collections.emptyList(), 10, 100, Instant.now()));

        repository.delete(item);

        assertFalse(repository.has(item));
        assertThrows(EntityNotFoundException.class, () -> repository.delete(item));
    }

    @Test
    void byServer() {
        MarketplaceItem item1 = repository.add(new MarketplaceItem(546, 3, 1, 284, Collections.emptyList(), 10, 100, Instant.now()));
        MarketplaceItem item2 = repository.add(new MarketplaceItem(574, 4, 1, 39, Collections.emptyList(), 1, 50, Instant.now()));
        repository.add(new MarketplaceItem(546, 3, 2, 284, Collections.emptyList(), 10, 100, Instant.now()));

        List<MarketplaceItem> items = new ArrayList<>(repository.byServer(1));

        assertEquals(2, items.size());
        assertEquals(item1.id(), items.get(0).id());
        assertEquals(item2.id(), items.get(1).id());
    }
}
