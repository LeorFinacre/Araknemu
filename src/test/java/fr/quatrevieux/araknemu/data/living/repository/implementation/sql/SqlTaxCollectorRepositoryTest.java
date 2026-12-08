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
import fr.quatrevieux.araknemu.DatabaseTestCase;
import fr.quatrevieux.araknemu.core.dbal.executor.ConnectionPoolExecutor;
import fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException;
import fr.quatrevieux.araknemu.data.living.entity.guild.TaxCollector;
import fr.quatrevieux.araknemu.data.living.transformer.InstantTransformer;
import fr.quatrevieux.araknemu.data.value.Position;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.Instant;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqlTaxCollectorRepositoryTest extends DatabaseTestCase {
    private SqlTaxCollectorRepository repository;

    @BeforeEach
    @Override
    public void setUp() throws Exception {
        super.setUp();

        repository = new SqlTaxCollectorRepository(new ConnectionPoolExecutor(connection), new InstantTransformer());
        repository.initialize();
    }

    @AfterEach
    void tearDown() throws SQLException {
        repository.destroy();
    }

    private TaxCollector taxCollector(int serverId, int mapId) {
        return new TaxCollector(-1, serverId, 3, new Position(mapId, 150), Direction.SOUTH_WEST, 12, 45, 7, Instant.parse("2026-12-04T10:15:30Z"));
    }

    @Test
    void getNotFound() {
        assertThrows(EntityNotFoundException.class, () -> repository.get(new TaxCollector(42)));
    }

    @Test
    void addAndGet() {
        TaxCollector taxCollector = repository.add(taxCollector(1, 10340));

        assertNotEquals(-1, taxCollector.id());

        TaxCollector loaded = repository.get(new TaxCollector(taxCollector.id()));

        assertEquals(taxCollector.id(), loaded.id());
        assertEquals(1, loaded.serverId());
        assertEquals(3, loaded.guildId());
        assertEquals(new Position(10340, 150), loaded.position());
        assertEquals(Direction.SOUTH_WEST, loaded.orientation());
        assertEquals(12, loaded.firstName());
        assertEquals(45, loaded.lastName());
        assertEquals(7, loaded.hirerId());
        assertEquals(Instant.parse("2026-12-04T10:15:30Z"), loaded.hireDate());
        assertEquals(0, loaded.experience());
        assertEquals(0, loaded.kamas());
    }

    @Test
    void has() {
        TaxCollector taxCollector = repository.add(taxCollector(1, 10340));

        assertTrue(repository.has(taxCollector));
        assertFalse(repository.has(new TaxCollector(taxCollector.id() + 1)));
    }

    @Test
    void delete() {
        TaxCollector taxCollector = repository.add(taxCollector(1, 10340));

        repository.delete(taxCollector);

        assertFalse(repository.has(taxCollector));
        assertThrows(EntityNotFoundException.class, () -> repository.delete(taxCollector));
    }

    @Test
    void save() {
        TaxCollector taxCollector = repository.add(taxCollector(1, 10340));

        taxCollector.setExperience(1500);
        taxCollector.setKamas(250);
        repository.save(taxCollector);

        TaxCollector loaded = repository.get(new TaxCollector(taxCollector.id()));

        assertEquals(1500, loaded.experience());
        assertEquals(250, loaded.kamas());
        assertThrows(EntityNotFoundException.class, () -> repository.save(new TaxCollector(404)));
    }

    @Test
    void byServer() {
        repository.add(taxCollector(1, 10340));
        repository.add(taxCollector(1, 10300));
        repository.add(taxCollector(2, 10540));

        assertEquals(
            "10300,10340",
            repository.byServer(1).stream().map(t -> Integer.toString(t.position().map())).sorted().collect(Collectors.joining(","))
        );
        assertTrue(repository.byServer(3).isEmpty());
    }
}
