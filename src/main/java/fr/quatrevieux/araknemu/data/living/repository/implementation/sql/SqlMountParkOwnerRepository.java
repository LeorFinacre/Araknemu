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
import fr.quatrevieux.araknemu.data.living.entity.guild.MountParkOwner;
import fr.quatrevieux.araknemu.data.living.repository.guild.MountParkOwnerRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;

/**
 * SQL implementation for mount parks ownership
 */
final class SqlMountParkOwnerRepository implements MountParkOwnerRepository {
    private final QueryExecutor executor;
    private final RepositoryUtils<MountParkOwner> utils;

    public SqlMountParkOwnerRepository(QueryExecutor executor) {
        this.executor = executor;
        this.utils = new RepositoryUtils<>(this.executor, new Loader());
    }

    @Override
    public void initialize() throws RepositoryException {
        try {
            executor.query(
                "CREATE TABLE MOUNT_PARK_OWNER (" +
                    "MAP_ID INTEGER," +
                    "SERVER_ID INTEGER," +
                    "GUILD_ID INTEGER NOT NULL," +
                    "ACCOUNT_ID INTEGER NOT NULL," +
                    "SALE_PRICE BIGINT NOT NULL," +
                    "PRIMARY KEY (MAP_ID, SERVER_ID)" +
                ")"
            );
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public void destroy() throws RepositoryException {
        try {
            executor.query("DROP TABLE MOUNT_PARK_OWNER");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public Collection<MountParkOwner> byServer(int serverId) {
        return utils.findAll(
            "SELECT * FROM MOUNT_PARK_OWNER WHERE SERVER_ID = ?",
            stmt -> stmt.setInt(1, serverId)
        );
    }

    @Override
    public MountParkOwner add(MountParkOwner entity) throws RepositoryException {
        utils.update(
            "REPLACE INTO MOUNT_PARK_OWNER (MAP_ID, SERVER_ID, GUILD_ID, ACCOUNT_ID, SALE_PRICE) VALUES (?, ?, ?, ?, ?)",
            stmt -> {
                stmt.setInt(1, entity.mapId());
                stmt.setInt(2, entity.serverId());
                stmt.setInt(3, entity.guildId());
                stmt.setInt(4, entity.accountId());
                stmt.setLong(5, entity.salePrice());
            }
        );

        return entity;
    }

    @Override
    public void delete(MountParkOwner entity) throws RepositoryException {
        final int count = utils.update(
            "DELETE FROM MOUNT_PARK_OWNER WHERE MAP_ID = ? AND SERVER_ID = ?",
            stmt -> {
                stmt.setInt(1, entity.mapId());
                stmt.setInt(2, entity.serverId());
            }
        );

        if (count != 1) {
            throw new EntityNotFoundException();
        }
    }

    @Override
    public MountParkOwner get(MountParkOwner entity) throws RepositoryException {
        return utils.findOne(
            "SELECT * FROM MOUNT_PARK_OWNER WHERE MAP_ID = ? AND SERVER_ID = ?",
            stmt -> {
                stmt.setInt(1, entity.mapId());
                stmt.setInt(2, entity.serverId());
            }
        );
    }

    @Override
    public boolean has(MountParkOwner entity) throws RepositoryException {
        return utils.aggregate(
            "SELECT COUNT(*) FROM MOUNT_PARK_OWNER WHERE MAP_ID = ? AND SERVER_ID = ?",
            stmt -> {
                stmt.setInt(1, entity.mapId());
                stmt.setInt(2, entity.serverId());
            }
        ) > 0;
    }

    private static class Loader implements RepositoryUtils.Loader<MountParkOwner> {
        @Override
        public MountParkOwner create(Record record) throws SQLException {
            return new MountParkOwner(
                record.getInt("MAP_ID"),
                record.getInt("SERVER_ID"),
                record.getInt("GUILD_ID"),
                record.getInt("ACCOUNT_ID"),
                record.getNonNegativeLong("SALE_PRICE")
            );
        }

        @Override
        public MountParkOwner fillKeys(MountParkOwner entity, ResultSet keys) {
            throw new UnsupportedOperationException();
        }
    }
}
