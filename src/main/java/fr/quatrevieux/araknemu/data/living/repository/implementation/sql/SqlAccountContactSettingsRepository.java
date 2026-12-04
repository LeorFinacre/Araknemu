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
import fr.quatrevieux.araknemu.data.living.entity.account.AccountContactSettings;
import fr.quatrevieux.araknemu.data.living.repository.account.AccountContactSettingsRepository;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * SQL implementation of {@link AccountContactSettingsRepository}
 */
final class SqlAccountContactSettingsRepository implements AccountContactSettingsRepository {
    private final QueryExecutor executor;
    private final RepositoryUtils<AccountContactSettings> utils;

    public SqlAccountContactSettingsRepository(QueryExecutor executor) {
        this.executor = executor;
        this.utils = new RepositoryUtils<>(this.executor, new Loader());
    }

    @Override
    public void initialize() throws RepositoryException {
        try {
            executor.query(
                "CREATE TABLE ACCOUNT_CONTACT_SETTINGS (" +
                    "ACCOUNT_ID INTEGER," +
                    "SERVER_ID INTEGER," +
                    "NOTIFY_ON_CONNECT TINYINT(1)," +
                    "PRIMARY KEY (ACCOUNT_ID, SERVER_ID)" +
                ")"
            );
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public void destroy() throws RepositoryException {
        try {
            executor.query("DROP TABLE ACCOUNT_CONTACT_SETTINGS");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public AccountContactSettings add(AccountContactSettings entity) throws RepositoryException {
        utils.update(
            "REPLACE INTO ACCOUNT_CONTACT_SETTINGS (ACCOUNT_ID, SERVER_ID, NOTIFY_ON_CONNECT) VALUES (?, ?, ?)",
            stmt -> {
                stmt.setInt(1, entity.accountId());
                stmt.setInt(2, entity.serverId());
                stmt.setBoolean(3, entity.notifyOnConnect());
            }
        );

        return entity;
    }

    @Override
    public void delete(AccountContactSettings entity) throws RepositoryException {
        final int count = utils.update(
            "DELETE FROM ACCOUNT_CONTACT_SETTINGS WHERE ACCOUNT_ID = ? AND SERVER_ID = ?",
            stmt -> {
                stmt.setInt(1, entity.accountId());
                stmt.setInt(2, entity.serverId());
            }
        );

        if (count != 1) {
            throw new EntityNotFoundException();
        }
    }

    @Override
    public AccountContactSettings get(AccountContactSettings entity) throws RepositoryException {
        return utils.findOne(
            "SELECT * FROM ACCOUNT_CONTACT_SETTINGS WHERE ACCOUNT_ID = ? AND SERVER_ID = ?",
            stmt -> {
                stmt.setInt(1, entity.accountId());
                stmt.setInt(2, entity.serverId());
            }
        );
    }

    @Override
    public boolean has(AccountContactSettings entity) throws RepositoryException {
        return utils.aggregate(
            "SELECT COUNT(*) FROM ACCOUNT_CONTACT_SETTINGS WHERE ACCOUNT_ID = ? AND SERVER_ID = ?",
            stmt -> {
                stmt.setInt(1, entity.accountId());
                stmt.setInt(2, entity.serverId());
            }
        ) > 0;
    }

    private static class Loader implements RepositoryUtils.Loader<AccountContactSettings> {
        @Override
        public AccountContactSettings create(Record record) throws SQLException {
            return new AccountContactSettings(
                record.getInt("ACCOUNT_ID"),
                record.getInt("SERVER_ID"),
                record.getBoolean("NOTIFY_ON_CONNECT")
            );
        }

        @Override
        public AccountContactSettings fillKeys(AccountContactSettings entity, ResultSet keys) throws SQLException {
            throw new UnsupportedOperationException();
        }
    }
}
