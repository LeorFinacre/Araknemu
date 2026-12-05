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
import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.living.entity.account.HouseChestItem;
import fr.quatrevieux.araknemu.data.living.entity.account.HouseChestStorage;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.data.world.transformer.ItemEffectsTransformer;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqlHouseChestItemRepositoryTest extends GameBaseCase {
    private SqlHouseChestItemRepository repository;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.use(HouseChestItem.class);

        repository = new SqlHouseChestItemRepository(
            new ConnectionPoolExecutor(app.database().get("game")),
            container.get(ItemEffectsTransformer.class)
        );
    }

    @Test
    void addAndGet() {
        repository.add(new HouseChestItem(5, 1, 3, 39, Arrays.asList(new ItemTemplateEffectEntry(Effect.ADD_STRENGTH, 10, 0, 0, "")), 4));

        HouseChestItem item = repository.get(new HouseChestItem(5, 1, 3, 0, new ArrayList<>(), 0));

        assertEquals(5, item.chestId());
        assertEquals(1, item.serverId());
        assertEquals(3, item.entryId());
        assertEquals(39, item.itemTemplateId());
        assertEquals(4, item.quantity());
        assertEquals(1, item.effects().size());
        assertEquals(Effect.ADD_STRENGTH, item.effects().get(0).effect());
    }

    @Test
    void getNotFound() {
        assertThrows(EntityNotFoundException.class, () -> repository.get(new HouseChestItem(5, 1, 3, 0, new ArrayList<>(), 0)));
    }

    @Test
    void has() {
        repository.add(new HouseChestItem(5, 1, 3, 39, new ArrayList<>(), 4));

        assertTrue(repository.has(new HouseChestItem(5, 1, 3, 0, new ArrayList<>(), 0)));
        assertFalse(repository.has(new HouseChestItem(5, 2, 3, 0, new ArrayList<>(), 0)));
        assertFalse(repository.has(new HouseChestItem(5, 1, 4, 0, new ArrayList<>(), 0)));
    }

    @Test
    void update() {
        HouseChestItem item = repository.add(new HouseChestItem(5, 1, 3, 39, new ArrayList<>(), 4));

        item.setQuantity(10);
        repository.update(item);

        assertEquals(10, repository.get(item).quantity());
        assertThrows(EntityNotFoundException.class, () -> repository.update(new HouseChestItem(5, 1, 404, 39, new ArrayList<>(), 4)));
    }

    @Test
    void delete() {
        HouseChestItem item = repository.add(new HouseChestItem(5, 1, 3, 39, new ArrayList<>(), 4));

        repository.delete(item);

        assertFalse(repository.has(item));
        assertThrows(EntityNotFoundException.class, () -> repository.delete(item));
    }

    @Test
    void byChest() {
        repository.add(new HouseChestItem(5, 1, 1, 39, new ArrayList<>(), 4));
        repository.add(new HouseChestItem(5, 1, 2, 40, new ArrayList<>(), 1));
        repository.add(new HouseChestItem(5, 2, 1, 39, new ArrayList<>(), 1));
        repository.add(new HouseChestItem(6, 1, 1, 39, new ArrayList<>(), 1));

        assertEquals(2, repository.byChest(new HouseChestStorage(5, 1, 0, "")).size());
        assertEquals(1, repository.byChest(new HouseChestStorage(6, 1, 0, "")).size());
        assertEquals(0, repository.byChest(new HouseChestStorage(7, 1, 0, "")).size());
    }
}
