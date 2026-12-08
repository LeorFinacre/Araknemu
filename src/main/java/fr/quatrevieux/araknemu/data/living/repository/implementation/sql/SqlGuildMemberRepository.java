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

import fr.quatrevieux.araknemu.core.dbal.executor.QueryExecutor;
import fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException;
import fr.quatrevieux.araknemu.core.dbal.repository.Record;
import fr.quatrevieux.araknemu.core.dbal.repository.RepositoryException;
import fr.quatrevieux.araknemu.core.dbal.repository.RepositoryUtils;
import fr.quatrevieux.araknemu.data.living.entity.guild.GuildMember;
import fr.quatrevieux.araknemu.data.living.repository.guild.GuildMemberRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;

/**
 * SQL implementation of {@link GuildMemberRepository}
 */
final class SqlGuildMemberRepository implements GuildMemberRepository {
    private final QueryExecutor executor;
    private final RepositoryUtils<GuildMember> utils;

    public SqlGuildMemberRepository(QueryExecutor executor) {
        this.executor = executor;
        this.utils = new RepositoryUtils<>(this.executor, new Loader());
    }

    @Override
    public void initialize() throws RepositoryException {
        try {
            executor.query(
                "CREATE TABLE GUILD_MEMBER (" +
                    "PLAYER_ID INTEGER PRIMARY KEY," +
                    "GUILD_ID INTEGER," +
                    "MEMBER_RANK INTEGER," +
                    "MEMBER_RIGHTS INTEGER," +
                    "EXPERIENCE_PERCENT INTEGER," +
                    "GIVEN_EXPERIENCE BIGINT" +
                ")"
            );
            executor.query("CREATE INDEX IDX_GUILD_MEMBER_GUILD ON GUILD_MEMBER (GUILD_ID)");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public void destroy() throws RepositoryException {
        try {
            executor.query("DROP TABLE GUILD_MEMBER");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public GuildMember add(GuildMember entity) throws RepositoryException {
        utils.update(
            "REPLACE INTO GUILD_MEMBER (PLAYER_ID, GUILD_ID, MEMBER_RANK, MEMBER_RIGHTS, EXPERIENCE_PERCENT, GIVEN_EXPERIENCE) VALUES (?, ?, ?, ?, ?, ?)",
            stmt -> {
                stmt.setInt(1, entity.playerId());
                stmt.setInt(2, entity.guildId());
                stmt.setInt(3, entity.rank());
                stmt.setInt(4, entity.rights());
                stmt.setInt(5, entity.experiencePercent());
                stmt.setLong(6, entity.givenExperience());
            }
        );

        return entity;
    }

    @Override
    public void delete(GuildMember entity) throws RepositoryException {
        if (utils.update("DELETE FROM GUILD_MEMBER WHERE PLAYER_ID = ?", stmt -> stmt.setInt(1, entity.playerId())) < 1) {
            throw new EntityNotFoundException();
        }
    }

    @Override
    public GuildMember get(GuildMember entity) throws RepositoryException {
        return utils.findOne(
            "SELECT * FROM GUILD_MEMBER WHERE PLAYER_ID = ?",
            stmt -> stmt.setInt(1, entity.playerId())
        );
    }

    @Override
    public boolean has(GuildMember entity) throws RepositoryException {
        return utils.aggregate(
            "SELECT COUNT(*) FROM GUILD_MEMBER WHERE PLAYER_ID = ?",
            stmt -> stmt.setInt(1, entity.playerId())
        ) > 0;
    }

    @Override
    public Collection<GuildMember> byGuild(int guildId) {
        return utils.findAll(
            "SELECT * FROM GUILD_MEMBER WHERE GUILD_ID = ?",
            stmt -> stmt.setInt(1, guildId)
        );
    }

    @Override
    public void save(GuildMember member) throws RepositoryException {
        final int rows = utils.update(
            "UPDATE GUILD_MEMBER SET MEMBER_RANK = ?, MEMBER_RIGHTS = ?, EXPERIENCE_PERCENT = ?, GIVEN_EXPERIENCE = ? WHERE PLAYER_ID = ?",
            stmt -> {
                stmt.setInt(1, member.rank());
                stmt.setInt(2, member.rights());
                stmt.setInt(3, member.experiencePercent());
                stmt.setLong(4, member.givenExperience());
                stmt.setInt(5, member.playerId());
            }
        );

        if (rows != 1) {
            throw new EntityNotFoundException();
        }
    }

    private static class Loader implements RepositoryUtils.Loader<GuildMember> {
        @Override
        public GuildMember create(Record record) throws SQLException {
            return new GuildMember(
                record.getInt("PLAYER_ID"),
                record.getInt("GUILD_ID"),
                record.getNonNegativeInt("MEMBER_RANK"),
                record.getInt("MEMBER_RIGHTS"),
                record.getNonNegativeInt("EXPERIENCE_PERCENT"),
                record.getNonNegativeLong("GIVEN_EXPERIENCE")
            );
        }

        @Override
        public GuildMember fillKeys(GuildMember entity, ResultSet keys) throws SQLException {
            throw new UnsupportedOperationException();
        }
    }
}
