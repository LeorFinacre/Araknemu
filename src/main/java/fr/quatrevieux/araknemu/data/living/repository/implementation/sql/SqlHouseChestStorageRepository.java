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
import fr.quatrevieux.araknemu.data.living.entity.account.HouseChestStorage;
import fr.quatrevieux.araknemu.data.living.repository.account.HouseChestStorageRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;

/**
 * SQL implementation for house chests state
 */
final class SqlHouseChestStorageRepository implements HouseChestStorageRepository {
    private final QueryExecutor executor;
    private final RepositoryUtils<HouseChestStorage> utils;

    public SqlHouseChestStorageRepository(QueryExecutor executor) {
        this.executor = executor;
        this.utils = new RepositoryUtils<>(this.executor, new Loader());
    }

    @Override
    public void initialize() throws RepositoryException {
        try {
            executor.query(
                "CREATE TABLE HOUSE_CHEST_STORAGE (" +
                    "CHEST_ID INTEGER," +
                    "SERVER_ID INTEGER," +
                    "KAMAS BIGINT NOT NULL," +
                    "LOCK_CODE VARCHAR(8) NOT NULL," +
                    "PRIMARY KEY (CHEST_ID, SERVER_ID)" +
                ")"
            );
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public void destroy() throws RepositoryException {
        try {
            executor.query("DROP TABLE HOUSE_CHEST_STORAGE");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public Collection<HouseChestStorage> byServer(int serverId) {
        return utils.findAll(
            "SELECT * FROM HOUSE_CHEST_STORAGE WHERE SERVER_ID = ?",
            stmt -> stmt.setInt(1, serverId)
        );
    }

    @Override
    public HouseChestStorage add(HouseChestStorage entity) throws RepositoryException {
        utils.update(
            "REPLACE INTO HOUSE_CHEST_STORAGE (CHEST_ID, SERVER_ID, KAMAS, LOCK_CODE) VALUES (?, ?, ?, ?)",
            stmt -> {
                stmt.setInt(1, entity.chestId());
                stmt.setInt(2, entity.serverId());
                stmt.setLong(3, entity.kamas());
                stmt.setString(4, entity.lockCode());
            }
        );

        return entity;
    }

    @Override
    public void delete(HouseChestStorage entity) throws RepositoryException {
        final int count = utils.update(
            "DELETE FROM HOUSE_CHEST_STORAGE WHERE CHEST_ID = ? AND SERVER_ID = ?",
            stmt -> {
                stmt.setInt(1, entity.chestId());
                stmt.setInt(2, entity.serverId());
            }
        );

        if (count != 1) {
            throw new EntityNotFoundException();
        }
    }

    @Override
    public HouseChestStorage get(HouseChestStorage entity) throws RepositoryException {
        return utils.findOne(
            "SELECT * FROM HOUSE_CHEST_STORAGE WHERE CHEST_ID = ? AND SERVER_ID = ?",
            stmt -> {
                stmt.setInt(1, entity.chestId());
                stmt.setInt(2, entity.serverId());
            }
        );
    }

    @Override
    public boolean has(HouseChestStorage entity) throws RepositoryException {
        return utils.aggregate(
            "SELECT COUNT(*) FROM HOUSE_CHEST_STORAGE WHERE CHEST_ID = ? AND SERVER_ID = ?",
            stmt -> {
                stmt.setInt(1, entity.chestId());
                stmt.setInt(2, entity.serverId());
            }
        ) > 0;
    }

    private static class Loader implements RepositoryUtils.Loader<HouseChestStorage> {
        @Override
        public HouseChestStorage create(Record record) throws SQLException {
            return new HouseChestStorage(
                record.getInt("CHEST_ID"),
                record.getInt("SERVER_ID"),
                record.getNonNegativeLong("KAMAS"),
                record.getString("LOCK_CODE")
            );
        }

        @Override
        public HouseChestStorage fillKeys(HouseChestStorage entity, ResultSet keys) {
            throw new UnsupportedOperationException();
        }
    }
}
