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
import fr.quatrevieux.araknemu.data.world.entity.mount.MountTemplate;
import fr.quatrevieux.araknemu.data.world.repository.mount.MountTemplateRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;

/**
 * SQL implementation of the mount models repository
 */
final class SqlMountTemplateRepository implements MountTemplateRepository {
    private final QueryExecutor executor;
    private final RepositoryUtils<MountTemplate> utils;

    public SqlMountTemplateRepository(QueryExecutor executor) {
        this.executor = executor;
        this.utils = new RepositoryUtils<>(this.executor, new Loader());
    }

    @Override
    public void initialize() throws RepositoryException {
        try {
            executor.query(
                "CREATE TABLE MOUNT_TEMPLATE (" +
                    "MOUNT_ID INTEGER PRIMARY KEY," +
                    "MOUNT_NAME VARCHAR(64) NOT NULL," +
                    "CERTIFICATE_ID INTEGER NOT NULL" +
                ")"
            );
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public void destroy() throws RepositoryException {
        try {
            executor.query("DROP TABLE MOUNT_TEMPLATE");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public MountTemplate get(MountTemplate entity) throws RepositoryException {
        return utils.findOne(
            "SELECT * FROM MOUNT_TEMPLATE WHERE MOUNT_ID = ?",
            stmt -> stmt.setInt(1, entity.id())
        );
    }

    @Override
    public boolean has(MountTemplate entity) throws RepositoryException {
        return utils.aggregate(
            "SELECT COUNT(*) FROM MOUNT_TEMPLATE WHERE MOUNT_ID = ?",
            stmt -> stmt.setInt(1, entity.id())
        ) > 0;
    }

    @Override
    public Collection<MountTemplate> all() {
        return utils.findAll("SELECT * FROM MOUNT_TEMPLATE");
    }

    private static class Loader implements RepositoryUtils.Loader<MountTemplate> {
        @Override
        public MountTemplate create(Record record) throws SQLException {
            return new MountTemplate(
                record.getNonNegativeInt("MOUNT_ID"),
                record.getString("MOUNT_NAME"),
                record.getNonNegativeInt("CERTIFICATE_ID")
            );
        }

        @Override
        public MountTemplate fillKeys(MountTemplate entity, ResultSet keys) {
            throw new RepositoryException("Read-only entity");
        }
    }
}
