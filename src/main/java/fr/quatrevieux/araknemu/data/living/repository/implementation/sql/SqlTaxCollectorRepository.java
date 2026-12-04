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
import fr.quatrevieux.araknemu.core.dbal.executor.QueryExecutor;
import fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException;
import fr.quatrevieux.araknemu.core.dbal.repository.Record;
import fr.quatrevieux.araknemu.core.dbal.repository.RepositoryException;
import fr.quatrevieux.araknemu.core.dbal.repository.RepositoryUtils;
import fr.quatrevieux.araknemu.data.living.entity.guild.TaxCollector;
import fr.quatrevieux.araknemu.data.living.repository.guild.TaxCollectorRepository;
import fr.quatrevieux.araknemu.data.transformer.Transformer;
import fr.quatrevieux.araknemu.data.value.Position;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Collection;

/**
 * SQL implementation of {@link TaxCollectorRepository}
 */
final class SqlTaxCollectorRepository implements TaxCollectorRepository {
    private final QueryExecutor executor;
    private final RepositoryUtils<TaxCollector> utils;
    private final Transformer<Instant> instantTransformer;

    public SqlTaxCollectorRepository(QueryExecutor executor, Transformer<Instant> instantTransformer) {
        this.executor = executor;
        this.instantTransformer = instantTransformer;
        this.utils = new RepositoryUtils<>(this.executor, new Loader());
    }

    @Override
    public void initialize() throws RepositoryException {
        try {
            executor.query(
                "CREATE TABLE TAX_COLLECTOR (" +
                    "TAX_COLLECTOR_ID INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "SERVER_ID INTEGER," +
                    "GUILD_ID INTEGER," +
                    "MAP_ID INTEGER," +
                    "CELL_ID INTEGER," +
                    "ORIENTATION INTEGER," +
                    "FIRST_NAME INTEGER," +
                    "LAST_NAME INTEGER," +
                    "HIRER_ID INTEGER," +
                    "HIRE_DATE TEXT," +
                    "EXPERIENCE BIGINT," +
                    "KAMAS BIGINT" +
                ")"
            );
            executor.query("CREATE INDEX IDX_TAX_COLLECTOR_SERVER ON TAX_COLLECTOR (SERVER_ID)");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public void destroy() throws RepositoryException {
        try {
            executor.query("DROP TABLE TAX_COLLECTOR");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public TaxCollector add(TaxCollector entity) throws RepositoryException {
        return utils.update(
            "INSERT INTO TAX_COLLECTOR " +
                "(SERVER_ID, GUILD_ID, MAP_ID, CELL_ID, ORIENTATION, FIRST_NAME, LAST_NAME, HIRER_ID, HIRE_DATE, EXPERIENCE, KAMAS) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
            stmt -> {
                stmt.setInt(1, entity.serverId());
                stmt.setInt(2, entity.guildId());
                stmt.setInt(3, entity.position().map());
                stmt.setInt(4, entity.position().cell());
                stmt.setInt(5, entity.orientation().ordinal());
                stmt.setInt(6, entity.firstName());
                stmt.setInt(7, entity.lastName());
                stmt.setInt(8, entity.hirerId());
                stmt.setString(9, instantTransformer.serialize(entity.hireDate()));
                stmt.setLong(10, entity.experience());
                stmt.setLong(11, entity.kamas());
            },
            entity
        );
    }

    @Override
    public void delete(TaxCollector entity) throws RepositoryException {
        if (utils.update("DELETE FROM TAX_COLLECTOR WHERE TAX_COLLECTOR_ID = ?", stmt -> stmt.setInt(1, entity.id())) < 1) {
            throw new EntityNotFoundException();
        }
    }

    @Override
    public TaxCollector get(TaxCollector entity) throws RepositoryException {
        return utils.findOne(
            "SELECT * FROM TAX_COLLECTOR WHERE TAX_COLLECTOR_ID = ?",
            stmt -> stmt.setInt(1, entity.id())
        );
    }

    @Override
    public boolean has(TaxCollector entity) throws RepositoryException {
        return utils.aggregate(
            "SELECT COUNT(*) FROM TAX_COLLECTOR WHERE TAX_COLLECTOR_ID = ?",
            stmt -> stmt.setInt(1, entity.id())
        ) > 0;
    }

    @Override
    public Collection<TaxCollector> byServer(int serverId) {
        return utils.findAll(
            "SELECT * FROM TAX_COLLECTOR WHERE SERVER_ID = ?",
            stmt -> stmt.setInt(1, serverId)
        );
    }

    @Override
    public void save(TaxCollector taxCollector) {
        final int rows = utils.update(
            "UPDATE TAX_COLLECTOR SET EXPERIENCE = ?, KAMAS = ? WHERE TAX_COLLECTOR_ID = ?",
            stmt -> {
                stmt.setLong(1, taxCollector.experience());
                stmt.setLong(2, taxCollector.kamas());
                stmt.setInt(3, taxCollector.id());
            }
        );

        if (rows != 1) {
            throw new EntityNotFoundException();
        }
    }

    private class Loader implements RepositoryUtils.Loader<TaxCollector> {
        private final Direction[] directions = Direction.values();

        @Override
        public TaxCollector create(Record record) throws SQLException {
            return new TaxCollector(
                record.getInt("TAX_COLLECTOR_ID"),
                record.getInt("SERVER_ID"),
                record.getInt("GUILD_ID"),
                new Position(record.getNonNegativeInt("MAP_ID"), record.getNonNegativeInt("CELL_ID")),
                record.getArrayValue("ORIENTATION", directions),
                record.getNonNegativeInt("FIRST_NAME"),
                record.getNonNegativeInt("LAST_NAME"),
                record.getInt("HIRER_ID"),
                record.unserialize("HIRE_DATE", instantTransformer),
                record.getNonNegativeLong("EXPERIENCE"),
                record.getNonNegativeLong("KAMAS")
            );
        }

        @Override
        public TaxCollector fillKeys(TaxCollector entity, ResultSet keys) throws SQLException {
            return entity.withId(keys.getInt(1));
        }
    }
}
