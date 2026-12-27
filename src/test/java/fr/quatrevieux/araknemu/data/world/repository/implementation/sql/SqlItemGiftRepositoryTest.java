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
import fr.quatrevieux.araknemu.data.world.entity.item.ItemGift;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqlItemGiftRepositoryTest extends GameBaseCase {
    private SqlItemGiftRepository repository;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        repository = new SqlItemGiftRepository(
            new ConnectionPoolExecutor(app.database().get("game"))
        );

        dataSet.pushItemGift(8335, 1575, 20);
        dataSet.pushItemGift(8335, 274, 18);
        dataSet.pushItemGift(8336, 274, 18);
    }

    @Test
    void getNotFound() {
        assertThrows(EntityNotFoundException.class, () -> repository.get(new ItemGift(8335, 404, 1)));
    }

    @Test
    void getFound() {
        ItemGift gift = repository.get(new ItemGift(8335, 1575, 1));

        assertEquals(8335, gift.giftId());
        assertEquals(1575, gift.itemTemplateId());
        assertEquals(20, gift.weight());
    }

    @Test
    void has() {
        assertTrue(repository.has(new ItemGift(8336, 274, 1)));
        assertFalse(repository.has(new ItemGift(8336, 1575, 1)));
    }

    @Test
    void all() {
        assertEquals(3, repository.all().size());
    }
}
