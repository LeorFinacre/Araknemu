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
import fr.quatrevieux.araknemu.data.living.entity.account.HouseOwner;
import fr.quatrevieux.araknemu.data.living.repository.account.HouseOwnerRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;

/**
 * SQL implementation for houses ownership
 */
final class SqlHouseOwnerRepository implements HouseOwnerRepository {
    private final QueryExecutor executor;
    private final RepositoryUtils<HouseOwner> utils;

    public SqlHouseOwnerRepository(QueryExecutor executor) {
        this.executor = executor;
        this.utils = new RepositoryUtils<>(this.executor, new Loader());
    }

    @Override
    public void initialize() throws RepositoryException {
        try {
            executor.query(
                "CREATE TABLE HOUSE_OWNER (" +
                    "HOUSE_ID INTEGER," +
                    "SERVER_ID INTEGER," +
                    "ACCOUNT_ID INTEGER NOT NULL," +
                    "SALE_PRICE BIGINT NOT NULL," +
                    "LOCK_CODE VARCHAR(8) NOT NULL," +
                    "GUILD_ID INTEGER NOT NULL DEFAULT 0," +
                    "GUILD_RIGHTS INTEGER NOT NULL DEFAULT 0," +
                    "PRIMARY KEY (HOUSE_ID, SERVER_ID)" +
                ")"
            );
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public void destroy() throws RepositoryException {
        try {
            executor.query("DROP TABLE HOUSE_OWNER");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public Collection<HouseOwner> byServer(int serverId) {
        return utils.findAll(
            "SELECT * FROM HOUSE_OWNER WHERE SERVER_ID = ?",
            stmt -> stmt.setInt(1, serverId)
        );
    }

    @Override
    public HouseOwner add(HouseOwner entity) throws RepositoryException {
        utils.update(
            "REPLACE INTO HOUSE_OWNER (HOUSE_ID, SERVER_ID, ACCOUNT_ID, SALE_PRICE, LOCK_CODE, GUILD_ID, GUILD_RIGHTS) VALUES (?, ?, ?, ?, ?, ?, ?)",
            stmt -> {
                stmt.setInt(1, entity.houseId());
                stmt.setInt(2, entity.serverId());
                stmt.setInt(3, entity.accountId());
                stmt.setLong(4, entity.salePrice());
                stmt.setString(5, entity.lockCode());
                stmt.setInt(6, entity.guildId());
                stmt.setInt(7, entity.guildRights());
            }
        );

        return entity;
    }

    @Override
    public void delete(HouseOwner entity) throws RepositoryException {
        final int count = utils.update(
            "DELETE FROM HOUSE_OWNER WHERE HOUSE_ID = ? AND SERVER_ID = ?",
            stmt -> {
                stmt.setInt(1, entity.houseId());
                stmt.setInt(2, entity.serverId());
            }
        );

        if (count != 1) {
            throw new EntityNotFoundException();
        }
    }

    @Override
    public HouseOwner get(HouseOwner entity) throws RepositoryException {
        return utils.findOne(
            "SELECT * FROM HOUSE_OWNER WHERE HOUSE_ID = ? AND SERVER_ID = ?",
            stmt -> {
                stmt.setInt(1, entity.houseId());
                stmt.setInt(2, entity.serverId());
            }
        );
    }

    @Override
    public boolean has(HouseOwner entity) throws RepositoryException {
        return utils.aggregate(
            "SELECT COUNT(*) FROM HOUSE_OWNER WHERE HOUSE_ID = ? AND SERVER_ID = ?",
            stmt -> {
                stmt.setInt(1, entity.houseId());
                stmt.setInt(2, entity.serverId());
            }
        ) > 0;
    }

    private static class Loader implements RepositoryUtils.Loader<HouseOwner> {
        @Override
        public HouseOwner create(Record record) throws SQLException {
            return new HouseOwner(
                record.getInt("HOUSE_ID"),
                record.getInt("SERVER_ID"),
                record.getInt("ACCOUNT_ID"),
                record.getNonNegativeLong("SALE_PRICE"),
                record.getString("LOCK_CODE"),
                record.getInt("GUILD_ID"),
                record.getInt("GUILD_RIGHTS")
            );
        }

        @Override
        public HouseOwner fillKeys(HouseOwner entity, ResultSet keys) {
            throw new UnsupportedOperationException();
        }
    }
}
