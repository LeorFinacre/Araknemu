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

import fr.arakne.utils.maps.constant.Direction;
import fr.arakne.utils.value.Colors;
import fr.quatrevieux.araknemu.DatabaseTestCase;
import fr.quatrevieux.araknemu.core.dbal.executor.ConnectionPoolExecutor;
import fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException;
import fr.quatrevieux.araknemu.data.living.entity.player.Merchant;
import fr.quatrevieux.araknemu.data.value.Position;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqlMerchantRepositoryTest extends DatabaseTestCase {
    private SqlMerchantRepository repository;

    @BeforeEach
    @Override
    public void setUp() throws Exception {
        super.setUp();

        repository = new SqlMerchantRepository(new ConnectionPoolExecutor(connection));
        repository.initialize();
    }

    @AfterEach
    void tearDown() throws SQLException {
        repository.destroy();
    }

    @Test
    void getNotFound() {
        assertThrows(EntityNotFoundException.class, () -> repository.get(new Merchant(1)));
    }

    @Test
    void addAndGet() {
        repository.add(merchant(1, 1, 10340));

        Merchant merchant = repository.get(new Merchant(1));

        assertEquals(1, merchant.playerId());
        assertEquals(1, merchant.serverId());
        assertEquals(new Position(10340, 250), merchant.position());
        assertEquals(Direction.SOUTH_WEST, merchant.orientation());
        assertEquals("Bob", merchant.name());
        assertEquals(10, merchant.gfxId());
        assertEquals("100x100", merchant.size());
        assertEquals(new Colors(123, -1, 456), merchant.colors());
        assertEquals("2411,,,,", merchant.accessories());
        assertEquals("My guild", merchant.guildName());
        assertEquals("1,2,3,4", merchant.guildEmblem());
        assertEquals(15, merchant.earnedKamas());
        assertTrue(repository.has(new Merchant(1)));
        assertFalse(repository.has(new Merchant(2)));
    }

    @Test
    void update() {
        Merchant merchant = repository.add(merchant(1, 1, 10340));

        merchant.setEarnedKamas(1000);
        repository.update(merchant);

        assertEquals(1000, repository.get(merchant).earnedKamas());
        assertThrows(EntityNotFoundException.class, () -> repository.update(new Merchant(2)));
    }

    @Test
    void delete() {
        Merchant merchant = repository.add(merchant(1, 1, 10340));

        repository.delete(merchant);

        assertFalse(repository.has(merchant));
    }

    @Test
    void byMap() {
        repository.add(merchant(1, 1, 10340));
        repository.add(merchant(2, 1, 10340));
        repository.add(merchant(3, 1, 10540));
        repository.add(merchant(4, 2, 10340));

        assertEquals(2, repository.byMap(1, 10340).size());
        assertEquals(4, repository.byMap(2, 10340).stream().map(Merchant::playerId).collect(Collectors.toList()).get(0));
        assertTrue(repository.byMap(1, 404).isEmpty());
    }

    private Merchant merchant(int playerId, int serverId, int mapId) {
        return new Merchant(playerId, serverId, new Position(mapId, 250), Direction.SOUTH_WEST, "Bob", 10, "100x100", new Colors(123, -1, 456), "2411,,,,", "My guild", "1,2,3,4", 15);
    }
}
