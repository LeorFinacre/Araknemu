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
import fr.quatrevieux.araknemu.data.living.entity.mountpark.MountParkItem;
import fr.quatrevieux.araknemu.data.living.repository.mountpark.MountParkItemRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;

/**
 * SQL implementation of the mount park items repository
 */
final class SqlMountParkItemRepository implements MountParkItemRepository {
    private final QueryExecutor executor;
    private final RepositoryUtils<MountParkItem> utils;

    public SqlMountParkItemRepository(QueryExecutor executor) {
        this.executor = executor;
        this.utils = new RepositoryUtils<>(this.executor, new Loader());
    }

    @Override
    public void initialize() throws RepositoryException {
        try {
            executor.query(
                "CREATE TABLE MOUNT_PARK_ITEM (" +
                    "MAP_ID INTEGER," +
                    "SERVER_ID INTEGER," +
                    "CELL_ID INTEGER," +
                    "ITEM_TEMPLATE_ID INTEGER NOT NULL," +
                    "DURABILITY INTEGER NOT NULL," +
                    "MAX_DURABILITY INTEGER NOT NULL," +
                    "PRIMARY KEY (MAP_ID, SERVER_ID, CELL_ID)" +
                ")"
            );
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public void destroy() throws RepositoryException {
        try {
            executor.query("DROP TABLE MOUNT_PARK_ITEM");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public Collection<MountParkItem> byServer(int serverId) {
        return utils.findAll(
            "SELECT * FROM MOUNT_PARK_ITEM WHERE SERVER_ID = ?",
            stmt -> stmt.setInt(1, serverId)
        );
    }

    @Override
    public MountParkItem add(MountParkItem entity) throws RepositoryException {
        utils.update(
            "REPLACE INTO MOUNT_PARK_ITEM (MAP_ID, SERVER_ID, CELL_ID, ITEM_TEMPLATE_ID, DURABILITY, MAX_DURABILITY) VALUES (?, ?, ?, ?, ?, ?)",
            stmt -> {
                stmt.setInt(1, entity.mapId());
                stmt.setInt(2, entity.serverId());
                stmt.setInt(3, entity.cellId());
                stmt.setInt(4, entity.itemTemplateId());
                stmt.setInt(5, entity.durability());
                stmt.setInt(6, entity.maxDurability());
            }
        );

        return entity;
    }

    @Override
    public void save(MountParkItem item) {
        utils.update(
            "UPDATE MOUNT_PARK_ITEM SET DURABILITY = ? WHERE MAP_ID = ? AND SERVER_ID = ? AND CELL_ID = ?",
            stmt -> {
                stmt.setInt(1, item.durability());
                stmt.setInt(2, item.mapId());
                stmt.setInt(3, item.serverId());
                stmt.setInt(4, item.cellId());
            }
        );
    }

    @Override
    public void delete(MountParkItem entity) throws RepositoryException {
        if (utils.update("DELETE FROM MOUNT_PARK_ITEM WHERE MAP_ID = ? AND SERVER_ID = ? AND CELL_ID = ?", stmt -> {
            stmt.setInt(1, entity.mapId());
            stmt.setInt(2, entity.serverId());
            stmt.setInt(3, entity.cellId());
        }) < 1) {
            throw new EntityNotFoundException();
        }
    }

    @Override
    public MountParkItem get(MountParkItem entity) throws RepositoryException {
        return utils.findOne(
            "SELECT * FROM MOUNT_PARK_ITEM WHERE MAP_ID = ? AND SERVER_ID = ? AND CELL_ID = ?",
            stmt -> {
                stmt.setInt(1, entity.mapId());
                stmt.setInt(2, entity.serverId());
                stmt.setInt(3, entity.cellId());
            }
        );
    }

    @Override
    public boolean has(MountParkItem entity) throws RepositoryException {
        return utils.aggregate(
            "SELECT COUNT(*) FROM MOUNT_PARK_ITEM WHERE MAP_ID = ? AND SERVER_ID = ? AND CELL_ID = ?",
            stmt -> {
                stmt.setInt(1, entity.mapId());
                stmt.setInt(2, entity.serverId());
                stmt.setInt(3, entity.cellId());
            }
        ) > 0;
    }

    private static class Loader implements RepositoryUtils.Loader<MountParkItem> {
        @Override
        public MountParkItem create(Record record) throws SQLException {
            return new MountParkItem(
                record.getNonNegativeInt("MAP_ID"),
                record.getInt("SERVER_ID"),
                record.getNonNegativeInt("CELL_ID"),
                record.getInt("ITEM_TEMPLATE_ID"),
                record.getNonNegativeInt("DURABILITY"),
                record.getNonNegativeInt("MAX_DURABILITY")
            );
        }

        @Override
        public MountParkItem fillKeys(MountParkItem entity, ResultSet keys) {
            throw new RepositoryException("Read-only entity");
        }
    }
}
