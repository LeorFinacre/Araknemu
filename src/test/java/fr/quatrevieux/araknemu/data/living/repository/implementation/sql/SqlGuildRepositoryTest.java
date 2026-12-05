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
import fr.quatrevieux.araknemu.data.living.entity.guild.Guild;
import fr.quatrevieux.araknemu.data.living.transformer.GuildEmblemTransformer;
import fr.quatrevieux.araknemu.data.living.transformer.GuildSpellsTransformer;
import fr.quatrevieux.araknemu.data.living.transformer.InstantTransformer;
import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.Instant;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqlGuildRepositoryTest extends DatabaseTestCase {
    private SqlGuildRepository repository;

    @BeforeEach
    @Override
    public void setUp() throws Exception {
        super.setUp();

        repository = new SqlGuildRepository(new ConnectionPoolExecutor(connection), new GuildEmblemTransformer(), new GuildSpellsTransformer(), new InstantTransformer());
        repository.initialize();
    }

    @AfterEach
    void tearDown() throws SQLException {
        repository.destroy();
    }

    private Guild guild(int serverId, String name) {
        Map<Integer, Integer> spells = new LinkedHashMap<>();
        spells.put(462, 0);
        spells.put(461, 2);

        return new Guild(-1, serverId, name, new GuildEmblem(1, 2, 3, 4), 1, 0, 0, 1000, 100, 100, 1, spells, Instant.parse("2026-10-01T12:30:00Z"));
    }

    @Test
    void getNotFound() {
        assertThrows(EntityNotFoundException.class, () -> repository.get(new Guild(42)));
    }

    @Test
    void addAndGet() {
        Guild guild = repository.add(guild(1, "my guild"));

        assertNotEquals(-1, guild.id());

        Guild loaded = repository.get(new Guild(guild.id()));

        assertEquals(guild.id(), loaded.id());
        assertEquals(1, loaded.serverId());
        assertEquals("my guild", loaded.name());
        assertEquals(new GuildEmblem(1, 2, 3, 4), loaded.emblem());
        assertEquals(1, loaded.level());
        assertEquals(0, loaded.experience());
        assertEquals(0, loaded.boostPoints());
        assertEquals(1000, loaded.taxCollectorPods());
        assertEquals(100, loaded.taxCollectorProspecting());
        assertEquals(100, loaded.taxCollectorWisdom());
        assertEquals(1, loaded.maxTaxCollectors());
        assertEquals(2, loaded.spells().size());
        assertEquals(2, loaded.spells().get(461));
        assertEquals(Instant.parse("2026-10-01T12:30:00Z"), loaded.creationDate());
    }

    @Test
    void has() {
        Guild guild = repository.add(guild(1, "my guild"));

        assertTrue(repository.has(guild));
        assertFalse(repository.has(new Guild(guild.id() + 1)));
    }

    @Test
    void delete() {
        Guild guild = repository.add(guild(1, "my guild"));
        repository.delete(guild);

        assertFalse(repository.has(guild));
        assertThrows(EntityNotFoundException.class, () -> repository.delete(guild));
    }

    @Test
    void byServer() {
        repository.add(guild(1, "first"));
        repository.add(guild(1, "second"));
        repository.add(guild(2, "other server"));

        Collection<Guild> guilds = repository.byServer(1);

        assertEquals("first,second", guilds.stream().map(Guild::name).sorted().collect(Collectors.joining(",")));
        assertTrue(repository.byServer(3).isEmpty());
    }

    @Test
    void save() {
        Guild guild = repository.add(guild(1, "my guild"));

        guild.setLevel(12);
        guild.setExperience(150000);
        guild.setBoostPoints(55);
        guild.setTaxCollectorPods(1200);
        guild.setTaxCollectorProspecting(110);
        guild.setTaxCollectorWisdom(120);
        guild.setMaxTaxCollectors(3);
        guild.spells().put(462, 5);

        repository.save(guild);

        Guild loaded = repository.get(guild);

        assertEquals(12, loaded.level());
        assertEquals(150000, loaded.experience());
        assertEquals(55, loaded.boostPoints());
        assertEquals(1200, loaded.taxCollectorPods());
        assertEquals(110, loaded.taxCollectorProspecting());
        assertEquals(120, loaded.taxCollectorWisdom());
        assertEquals(3, loaded.maxTaxCollectors());
        assertEquals(5, loaded.spells().get(462));
    }

    @Test
    void saveNotFound() {
        assertThrows(EntityNotFoundException.class, () -> repository.save(new Guild(42)));
    }
}
