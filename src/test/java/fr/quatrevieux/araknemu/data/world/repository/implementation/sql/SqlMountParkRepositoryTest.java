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
import fr.quatrevieux.araknemu.data.world.entity.environment.MountPark;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqlMountParkRepositoryTest extends GameBaseCase {
    private SqlMountParkRepository repository;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        repository = new SqlMountParkRepository(
            new ConnectionPoolExecutor(app.database().get("game"))
        );

        dataSet.pushMountParks();
    }

    @Test
    void getNotFound() {
        assertThrows(EntityNotFoundException.class, () -> repository.get(new MountPark(404, 0, 0, 0)));
    }

    @Test
    void getFound() {
        MountPark park = repository.get(new MountPark(10300, 0, 0, 0));

        assertEquals(10300, park.mapId());
        assertEquals(5, park.mountCapacity());
        assertEquals(10, park.itemCapacity());
        assertEquals(5000, park.price());
        assertFalse(park.isPublic());
    }

    @Test
    void has() {
        assertTrue(repository.has(new MountPark(10300, 0, 0, 0)));
        assertFalse(repository.has(new MountPark(404, 0, 0, 0)));
    }

    @Test
    void all() {
        List<MountPark> parks = new ArrayList<>(repository.all());

        assertEquals(2, parks.size());
        assertEquals(10300, parks.get(0).mapId());
        assertEquals(10540, parks.get(1).mapId());
        assertTrue(parks.get(1).isPublic());
    }
}
