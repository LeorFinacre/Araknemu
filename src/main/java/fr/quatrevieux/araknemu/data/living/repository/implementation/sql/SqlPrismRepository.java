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
import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.living.entity.conquest.Prism;
import fr.quatrevieux.araknemu.data.living.repository.conquest.PrismRepository;
import fr.quatrevieux.araknemu.data.transformer.Transformer;
import fr.quatrevieux.araknemu.data.value.Position;
import org.checkerframework.common.value.qual.IntRange;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Collection;

/**
 * SQL implementation of {@link PrismRepository}
 */
final class SqlPrismRepository implements PrismRepository {
    private final QueryExecutor executor;
    private final RepositoryUtils<Prism> utils;
    private final Transformer<Instant> instantTransformer;

    public SqlPrismRepository(QueryExecutor executor, Transformer<Instant> instantTransformer) {
        this.executor = executor;
        this.instantTransformer = instantTransformer;
        this.utils = new RepositoryUtils<>(this.executor, new Loader());
    }

    @Override
    public void initialize() throws RepositoryException {
        try {
            executor.query(
                "CREATE TABLE PRISM (" +
                    "PRISM_ID INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "SERVER_ID INTEGER NOT NULL," +
                    "ALIGNMENT INTEGER NOT NULL," +
                    "SUBAREA_ID INTEGER NOT NULL," +
                    "MAP_ID INTEGER NOT NULL," +
                    "CELL_ID INTEGER NOT NULL," +
                    "PLACED_DATE TEXT NOT NULL," +
                    "GRADE INTEGER NOT NULL DEFAULT 1," +
                    "UNIQUE (SERVER_ID, SUBAREA_ID)" +
                ")"
            );
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public void destroy() throws RepositoryException {
        try {
            executor.query("DROP TABLE PRISM");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public Prism add(Prism entity) throws RepositoryException {
        return utils.update(
            "INSERT INTO PRISM (SERVER_ID, ALIGNMENT, SUBAREA_ID, MAP_ID, CELL_ID, PLACED_DATE, GRADE) VALUES (?, ?, ?, ?, ?, ?, ?)",
            stmt -> {
                stmt.setInt(1, entity.serverId());
                stmt.setInt(2, entity.alignment().id());
                stmt.setInt(3, entity.subAreaId());
                stmt.setInt(4, entity.position().map());
                stmt.setInt(5, entity.position().cell());
                stmt.setString(6, instantTransformer.serialize(entity.placedDate()));
                stmt.setInt(7, entity.grade());
            },
            entity
        );
    }

    @Override
    public void delete(Prism entity) throws RepositoryException {
        if (utils.update("DELETE FROM PRISM WHERE PRISM_ID = ?", stmt -> stmt.setInt(1, entity.id())) < 1) {
            throw new EntityNotFoundException();
        }
    }

    @Override
    public Prism get(Prism entity) throws RepositoryException {
        return utils.findOne(
            "SELECT * FROM PRISM WHERE PRISM_ID = ?",
            stmt -> stmt.setInt(1, entity.id())
        );
    }

    @Override
    public boolean has(Prism entity) throws RepositoryException {
        return utils.aggregate(
            "SELECT COUNT(*) FROM PRISM WHERE PRISM_ID = ?",
            stmt -> stmt.setInt(1, entity.id())
        ) > 0;
    }

    @Override
    public Collection<Prism> byServer(int serverId) {
        return utils.findAll(
            "SELECT * FROM PRISM WHERE SERVER_ID = ?",
            stmt -> stmt.setInt(1, serverId)
        );
    }

    private class Loader implements RepositoryUtils.Loader<Prism> {
        @Override
        public Prism create(Record record) throws SQLException {
            return new Prism(
                record.getInt("PRISM_ID"),
                record.getInt("SERVER_ID"),
                Alignment.byId(record.getGTENegativeOneInt("ALIGNMENT")),
                record.getInt("SUBAREA_ID"),
                new Position(record.getNonNegativeInt("MAP_ID"), record.getNonNegativeInt("CELL_ID")),
                record.unserialize("PLACED_DATE", instantTransformer),
                grade(record.getInt("GRADE"))
            );
        }

        /**
         * Keep the grade between 1 and 10
         */
        private @IntRange(from = 1, to = 10) int grade(int value) {
            if (value < 1) {
                return 1;
            }

            if (value > 10) {
                return 10;
            }

            return value;
        }

        @Override
        public Prism fillKeys(Prism entity, ResultSet keys) throws SQLException {
            return entity.withId(keys.getInt(1));
        }
    }
}
