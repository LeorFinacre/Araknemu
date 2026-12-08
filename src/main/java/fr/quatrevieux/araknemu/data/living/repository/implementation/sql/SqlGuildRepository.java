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
import fr.quatrevieux.araknemu.data.living.entity.guild.Guild;
import fr.quatrevieux.araknemu.data.living.repository.guild.GuildRepository;
import fr.quatrevieux.araknemu.data.transformer.Transformer;
import fr.quatrevieux.araknemu.data.value.GuildEmblem;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Collection;
import java.util.Map;

/**
 * SQL implementation of {@link GuildRepository}
 */
final class SqlGuildRepository implements GuildRepository {
    private final QueryExecutor executor;
    private final RepositoryUtils<Guild> utils;
    private final Transformer<GuildEmblem> emblemTransformer;
    private final Transformer<Map<Integer, Integer>> spellsTransformer;
    private final Transformer<Instant> instantTransformer;

    public SqlGuildRepository(QueryExecutor executor, Transformer<GuildEmblem> emblemTransformer, Transformer<Map<Integer, Integer>> spellsTransformer, Transformer<Instant> instantTransformer) {
        this.executor = executor;
        this.emblemTransformer = emblemTransformer;
        this.spellsTransformer = spellsTransformer;
        this.instantTransformer = instantTransformer;
        this.utils = new RepositoryUtils<>(this.executor, new Loader());
    }

    @Override
    public void initialize() throws RepositoryException {
        try {
            executor.query(
                "CREATE TABLE GUILD (" +
                    "GUILD_ID INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "SERVER_ID INTEGER," +
                    "GUILD_NAME VARCHAR(32)," +
                    "GUILD_EMBLEM VARCHAR(64)," +
                    "GUILD_LEVEL INTEGER," +
                    "GUILD_EXPERIENCE BIGINT," +
                    "BOOST_POINTS INTEGER," +
                    "TAX_COLLECTOR_PODS INTEGER," +
                    "TAX_COLLECTOR_PROSPECTING INTEGER," +
                    "TAX_COLLECTOR_WISDOM INTEGER," +
                    "MAX_TAX_COLLECTORS INTEGER," +
                    "TAX_COLLECTOR_SPELLS VARCHAR(255)," +
                    "CREATION_DATE DATETIME," +
                    "UNIQUE (GUILD_NAME, SERVER_ID)" +
                ")"
            );
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public void destroy() throws RepositoryException {
        try {
            executor.query("DROP TABLE GUILD");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public Guild add(Guild entity) throws RepositoryException {
        return utils.update(
            "INSERT INTO GUILD " +
                "(SERVER_ID, GUILD_NAME, GUILD_EMBLEM, GUILD_LEVEL, GUILD_EXPERIENCE, BOOST_POINTS, TAX_COLLECTOR_PODS, TAX_COLLECTOR_PROSPECTING, TAX_COLLECTOR_WISDOM, MAX_TAX_COLLECTORS, TAX_COLLECTOR_SPELLS, CREATION_DATE) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
            stmt -> {
                stmt.setInt(1, entity.serverId());
                stmt.setString(2, entity.name());
                stmt.setString(3, emblemTransformer.serialize(entity.emblem()));
                stmt.setInt(4, entity.level());
                stmt.setLong(5, entity.experience());
                stmt.setInt(6, entity.boostPoints());
                stmt.setInt(7, entity.taxCollectorPods());
                stmt.setInt(8, entity.taxCollectorProspecting());
                stmt.setInt(9, entity.taxCollectorWisdom());
                stmt.setInt(10, entity.maxTaxCollectors());
                stmt.setString(11, spellsTransformer.serialize(entity.spells()));
                stmt.setString(12, instantTransformer.serialize(entity.creationDate()));
            },
            entity
        );
    }

    @Override
    public void delete(Guild entity) throws RepositoryException {
        if (utils.update("DELETE FROM GUILD WHERE GUILD_ID = ?", stmt -> stmt.setInt(1, entity.id())) < 1) {
            throw new EntityNotFoundException();
        }
    }

    @Override
    public Guild get(Guild entity) throws RepositoryException {
        return utils.findOne(
            "SELECT * FROM GUILD WHERE GUILD_ID = ?",
            stmt -> stmt.setInt(1, entity.id())
        );
    }

    @Override
    public boolean has(Guild entity) throws RepositoryException {
        return utils.aggregate(
            "SELECT COUNT(*) FROM GUILD WHERE GUILD_ID = ?",
            stmt -> stmt.setInt(1, entity.id())
        ) > 0;
    }

    @Override
    public Collection<Guild> byServer(int serverId) {
        return utils.findAll(
            "SELECT * FROM GUILD WHERE SERVER_ID = ?",
            stmt -> stmt.setInt(1, serverId)
        );
    }

    @Override
    public void save(Guild guild) throws RepositoryException {
        final int rows = utils.update(
            "UPDATE GUILD SET " +
                "GUILD_LEVEL = ?, GUILD_EXPERIENCE = ?, BOOST_POINTS = ?, TAX_COLLECTOR_PODS = ?, TAX_COLLECTOR_PROSPECTING = ?, TAX_COLLECTOR_WISDOM = ?, MAX_TAX_COLLECTORS = ?, TAX_COLLECTOR_SPELLS = ? " +
                "WHERE GUILD_ID = ?",
            stmt -> {
                stmt.setInt(1, guild.level());
                stmt.setLong(2, guild.experience());
                stmt.setInt(3, guild.boostPoints());
                stmt.setInt(4, guild.taxCollectorPods());
                stmt.setInt(5, guild.taxCollectorProspecting());
                stmt.setInt(6, guild.taxCollectorWisdom());
                stmt.setInt(7, guild.maxTaxCollectors());
                stmt.setString(8, spellsTransformer.serialize(guild.spells()));
                stmt.setInt(9, guild.id());
            }
        );

        if (rows != 1) {
            throw new EntityNotFoundException();
        }
    }

    private class Loader implements RepositoryUtils.Loader<Guild> {
        @Override
        public Guild create(Record record) throws SQLException {
            return new Guild(
                record.getInt("GUILD_ID"),
                record.getInt("SERVER_ID"),
                record.getString("GUILD_NAME"),
                record.unserialize("GUILD_EMBLEM", emblemTransformer),
                record.getPositiveInt("GUILD_LEVEL"),
                record.getNonNegativeLong("GUILD_EXPERIENCE"),
                record.getNonNegativeInt("BOOST_POINTS"),
                record.getNonNegativeInt("TAX_COLLECTOR_PODS"),
                record.getNonNegativeInt("TAX_COLLECTOR_PROSPECTING"),
                record.getNonNegativeInt("TAX_COLLECTOR_WISDOM"),
                record.getNonNegativeInt("MAX_TAX_COLLECTORS"),
                record.unserialize("TAX_COLLECTOR_SPELLS", spellsTransformer),
                record.unserialize("CREATION_DATE", instantTransformer)
            );
        }

        @Override
        public Guild fillKeys(Guild entity, ResultSet keys) throws SQLException {
            return entity.withId(keys.getInt(1));
        }
    }
}
