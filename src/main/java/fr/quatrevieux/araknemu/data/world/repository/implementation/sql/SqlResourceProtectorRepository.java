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

import fr.quatrevieux.araknemu.core.dbal.executor.QueryExecutor;
import fr.quatrevieux.araknemu.core.dbal.repository.Record;
import fr.quatrevieux.araknemu.core.dbal.repository.RepositoryException;
import fr.quatrevieux.araknemu.core.dbal.repository.RepositoryUtils;
import fr.quatrevieux.araknemu.data.world.entity.job.ResourceProtector;
import fr.quatrevieux.araknemu.data.world.repository.job.ResourceProtectorRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;

final class SqlResourceProtectorRepository implements ResourceProtectorRepository {
    private final QueryExecutor executor;
    private final RepositoryUtils<ResourceProtector> utils;

    public SqlResourceProtectorRepository(QueryExecutor executor) {
        this.executor = executor;
        this.utils = new RepositoryUtils<>(this.executor, new Loader());
    }

    @Override
    public void initialize() throws RepositoryException {
        try {
            executor.query(
                "CREATE TABLE RESOURCE_PROTECTOR (" +
                    "MONSTER_ID INTEGER PRIMARY KEY," +
                    "RESOURCE_ITEM_ID INTEGER NOT NULL," +
                    "BAG_ITEM_ID INTEGER NOT NULL," +
                    "QUANTITY INTEGER NOT NULL DEFAULT 50" +
                ")"
            );
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public void destroy() throws RepositoryException {
        try {
            executor.query("DROP TABLE RESOURCE_PROTECTOR");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public ResourceProtector get(ResourceProtector entity) throws RepositoryException {
        return utils.findOne(
            "SELECT * FROM RESOURCE_PROTECTOR WHERE MONSTER_ID = ?",
            stmt -> stmt.setInt(1, entity.monsterId())
        );
    }

    @Override
    public boolean has(ResourceProtector entity) throws RepositoryException {
        return utils.aggregate(
            "SELECT COUNT(*) FROM RESOURCE_PROTECTOR WHERE MONSTER_ID = ?",
            stmt -> stmt.setInt(1, entity.monsterId())
        ) > 0;
    }

    @Override
    public Collection<ResourceProtector> all() {
        return utils.findAll("SELECT * FROM RESOURCE_PROTECTOR");
    }

    private static class Loader implements RepositoryUtils.Loader<ResourceProtector> {
        @Override
        public ResourceProtector create(Record record) throws SQLException {
            return new ResourceProtector(
                record.getInt("MONSTER_ID"),
                record.getInt("RESOURCE_ITEM_ID"),
                record.getInt("BAG_ITEM_ID"),
                record.getInt("QUANTITY")
            );
        }

        @Override
        public ResourceProtector fillKeys(ResourceProtector entity, ResultSet keys) {
            throw new RepositoryException("Read-only entity");
        }
    }
}
