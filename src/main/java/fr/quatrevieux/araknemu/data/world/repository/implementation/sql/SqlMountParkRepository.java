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
import fr.quatrevieux.araknemu.data.world.entity.environment.MountPark;
import fr.quatrevieux.araknemu.data.world.repository.environment.MountParkRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;

/**
 * SQL implementation for mount parks
 */
final class SqlMountParkRepository implements MountParkRepository {
    private final QueryExecutor executor;
    private final RepositoryUtils<MountPark> utils;

    public SqlMountParkRepository(QueryExecutor executor) {
        this.executor = executor;
        this.utils = new RepositoryUtils<>(this.executor, new Loader());
    }

    @Override
    public void initialize() throws RepositoryException {
        try {
            executor.query(
                "CREATE TABLE MOUNT_PARK (" +
                    "MAP_ID INTEGER PRIMARY KEY," +
                    "MOUNT_CAPACITY INTEGER NOT NULL," +
                    "ITEM_CAPACITY INTEGER NOT NULL," +
                    "PRICE BIGINT NOT NULL," +
                    "MOUNT_CELL INTEGER NOT NULL DEFAULT 0," +
                    "CELLS TEXT NOT NULL DEFAULT ''" +
                ")"
            );
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public void destroy() throws RepositoryException {
        try {
            executor.query("DROP TABLE MOUNT_PARK");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public MountPark get(MountPark entity) throws RepositoryException {
        return utils.findOne(
            "SELECT * FROM MOUNT_PARK WHERE MAP_ID = ?",
            stmt -> stmt.setInt(1, entity.mapId())
        );
    }

    @Override
    public boolean has(MountPark entity) throws RepositoryException {
        return utils.aggregate(
            "SELECT COUNT(*) FROM MOUNT_PARK WHERE MAP_ID = ?",
            stmt -> stmt.setInt(1, entity.mapId())
        ) > 0;
    }

    @Override
    public Collection<MountPark> all() {
        return utils.findAll("SELECT * FROM MOUNT_PARK");
    }

    private static class Loader implements RepositoryUtils.Loader<MountPark> {
        @Override
        public MountPark create(Record record) throws SQLException {
            return new MountPark(
                record.getNonNegativeInt("MAP_ID"),
                record.getNonNegativeInt("MOUNT_CAPACITY"),
                record.getNonNegativeInt("ITEM_CAPACITY"),
                record.getNonNegativeLong("PRICE"),
                record.getNonNegativeInt("MOUNT_CELL"),
                record.getIntArray("CELLS", ';')
            );
        }

        @Override
        public MountPark fillKeys(MountPark entity, ResultSet keys) {
            throw new RepositoryException("Read-only entity");
        }
    }
}
