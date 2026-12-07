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
import fr.quatrevieux.araknemu.data.world.entity.environment.npc.MarketplaceBotPrice;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqlMarketplaceBotPriceRepositoryTest extends GameBaseCase {
    private SqlMarketplaceBotPriceRepository repository;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        repository = new SqlMarketplaceBotPriceRepository(
            new ConnectionPoolExecutor(app.database().get("game"))
        );

        dataSet
            .pushMarketplaceBotPrice(284, 10)
            .pushMarketplaceBotPrice(39, 150)
            .pushMarketplaceBotPrice(40, 0)
        ;
    }

    @Test
    void getNotFound() {
        assertThrows(EntityNotFoundException.class, () -> repository.get(new MarketplaceBotPrice(404, 1)));
    }

    @Test
    void getFound() {
        MarketplaceBotPrice price = repository.get(new MarketplaceBotPrice(39, 1));

        assertEquals(39, price.itemTemplateId());
        assertEquals(150, price.price());
    }

    @Test
    void has() {
        assertTrue(repository.has(new MarketplaceBotPrice(284, 1)));
        assertFalse(repository.has(new MarketplaceBotPrice(404, 1)));
    }

    @Test
    void allShouldIgnoreNullPrices() {
        List<MarketplaceBotPrice> prices = new ArrayList<>(repository.all());

        assertEquals(2, prices.size());
        assertEquals(39, prices.get(0).itemTemplateId());
        assertEquals(150, prices.get(0).price());
        assertEquals(284, prices.get(1).itemTemplateId());
        assertEquals(10, prices.get(1).price());
    }
}
