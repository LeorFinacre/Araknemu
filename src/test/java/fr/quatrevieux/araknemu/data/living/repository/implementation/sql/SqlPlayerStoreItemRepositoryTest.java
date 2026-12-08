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
import fr.quatrevieux.araknemu.data.living.entity.player.PlayerStoreItem;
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

class SqlPlayerStoreItemRepositoryTest extends DatabaseTestCase {
    private SqlPlayerStoreItemRepository repository;

    @BeforeEach
    @Override
    public void setUp() throws Exception {
        super.setUp();

        repository = new SqlPlayerStoreItemRepository(new ConnectionPoolExecutor(connection), new ItemEffectsTransformer());
        repository.initialize();
    }

    @AfterEach
    void tearDown() throws SQLException {
        repository.destroy();
    }

    @Test
    void getNotFound() {
        assertThrows(EntityNotFoundException.class, () -> repository.get(new PlayerStoreItem(1, 2, 0, null, 0, 0)));
    }

    @Test
    void addAndGet() {
        repository.add(new PlayerStoreItem(1, 5, 2411, Arrays.asList(new ItemTemplateEffectEntry(Effect.ADD_INTELLIGENCE, 2, 0, 0, "")), 3, 1500));

        PlayerStoreItem item = repository.get(new PlayerStoreItem(1, 5, 0, null, 0, 0));

        assertEquals(1, item.playerId());
        assertEquals(5, item.entryId());
        assertEquals(2411, item.itemTemplateId());
        assertEquals(1, item.effects().size());
        assertEquals(Effect.ADD_INTELLIGENCE, item.effects().get(0).effect());
        assertEquals(3, item.quantity());
        assertEquals(1500, item.price());
        assertTrue(repository.has(item));
        assertFalse(repository.has(new PlayerStoreItem(2, 5, 0, null, 0, 0)));
    }

    @Test
    void update() {
        PlayerStoreItem item = repository.add(new PlayerStoreItem(1, 5, 2411, Collections.emptyList(), 3, 100));

        item.setQuantity(8);
        item.setPrice(250);
        repository.update(item);

        assertEquals(8, repository.get(item).quantity());
        assertEquals(250, repository.get(item).price());
        assertThrows(EntityNotFoundException.class, () -> repository.update(new PlayerStoreItem(1, 6, 2411, Collections.emptyList(), 3, 100)));
    }

    @Test
    void delete() {
        PlayerStoreItem item = repository.add(new PlayerStoreItem(1, 5, 2411, Collections.emptyList(), 3, 100));

        repository.delete(item);

        assertFalse(repository.has(item));
        assertThrows(EntityNotFoundException.class, () -> repository.delete(item));
    }

    @Test
    void byPlayer() {
        repository.add(new PlayerStoreItem(1, 2, 2411, Collections.emptyList(), 3, 100));
        repository.add(new PlayerStoreItem(1, 1, 2414, Collections.emptyList(), 1, 50));
        repository.add(new PlayerStoreItem(2, 1, 2411, Collections.emptyList(), 3, 100));

        assertEquals(Arrays.asList(1, 2), repository.byPlayer(1).stream().map(PlayerStoreItem::entryId).collect(Collectors.toList()));
        assertEquals(1, repository.byPlayer(2).size());
        assertTrue(repository.byPlayer(3).isEmpty());
    }
}
