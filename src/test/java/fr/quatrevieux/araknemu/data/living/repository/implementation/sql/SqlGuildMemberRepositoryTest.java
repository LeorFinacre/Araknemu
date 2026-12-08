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
import fr.quatrevieux.araknemu.data.living.entity.guild.GuildMember;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqlGuildMemberRepositoryTest extends DatabaseTestCase {
    private SqlGuildMemberRepository repository;

    @BeforeEach
    @Override
    public void setUp() throws Exception {
        super.setUp();

        repository = new SqlGuildMemberRepository(new ConnectionPoolExecutor(connection));
        repository.initialize();
    }

    @AfterEach
    void tearDown() throws SQLException {
        repository.destroy();
    }

    @Test
    void getNotFound() {
        assertThrows(EntityNotFoundException.class, () -> repository.get(new GuildMember(1)));
    }

    @Test
    void addAndGet() {
        repository.add(new GuildMember(5, 2, 1, 1, 10, 1500));

        GuildMember member = repository.get(new GuildMember(5));

        assertEquals(5, member.playerId());
        assertEquals(2, member.guildId());
        assertEquals(1, member.rank());
        assertEquals(1, member.rights());
        assertEquals(10, member.experiencePercent());
        assertEquals(1500, member.givenExperience());
    }

    @Test
    void addShouldReplace() {
        repository.add(new GuildMember(5, 2, 1, 1, 10, 1500));
        repository.add(new GuildMember(5, 3, 0, 0, 0, 0));

        assertEquals(3, repository.get(new GuildMember(5)).guildId());
    }

    @Test
    void has() {
        repository.add(new GuildMember(5, 2, 1, 1, 10, 1500));

        assertTrue(repository.has(new GuildMember(5)));
        assertFalse(repository.has(new GuildMember(6)));
    }

    @Test
    void delete() {
        repository.add(new GuildMember(5, 2, 1, 1, 10, 1500));
        repository.delete(new GuildMember(5));

        assertFalse(repository.has(new GuildMember(5)));
        assertThrows(EntityNotFoundException.class, () -> repository.delete(new GuildMember(5)));
    }

    @Test
    void byGuild() {
        repository.add(new GuildMember(5, 2, 1, 1, 10, 1500));
        repository.add(new GuildMember(6, 2, 0, 0, 0, 0));
        repository.add(new GuildMember(7, 3, 1, 1, 0, 0));

        assertEquals("5,6", repository.byGuild(2).stream().map(m -> String.valueOf(m.playerId())).sorted().collect(Collectors.joining(",")));
        assertTrue(repository.byGuild(4).isEmpty());
    }

    @Test
    void save() {
        GuildMember member = repository.add(new GuildMember(5, 2, 0, 0, 0, 0));

        member.setRank(2);
        member.setRights(30);
        member.setExperiencePercent(25);
        member.setGivenExperience(4000);

        repository.save(member);

        GuildMember loaded = repository.get(member);

        assertEquals(2, loaded.rank());
        assertEquals(30, loaded.rights());
        assertEquals(25, loaded.experiencePercent());
        assertEquals(4000, loaded.givenExperience());
    }

    @Test
    void saveNotFound() {
        assertThrows(EntityNotFoundException.class, () -> repository.save(new GuildMember(42)));
    }
}
