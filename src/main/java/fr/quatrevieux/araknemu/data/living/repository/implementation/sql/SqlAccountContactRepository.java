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
import fr.quatrevieux.araknemu.data.constant.ContactType;
import fr.quatrevieux.araknemu.data.living.entity.account.AccountContact;
import fr.quatrevieux.araknemu.data.living.repository.account.AccountContactRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;

/**
 * SQL implementation of {@link AccountContactRepository}
 */
final class SqlAccountContactRepository implements AccountContactRepository {
    private static final ContactType[] TYPES = ContactType.values();

    private final QueryExecutor executor;
    private final RepositoryUtils<AccountContact> utils;

    public SqlAccountContactRepository(QueryExecutor executor) {
        this.executor = executor;
        this.utils = new RepositoryUtils<>(this.executor, new Loader());
    }

    @Override
    public void initialize() throws RepositoryException {
        try {
            executor.query(
                "CREATE TABLE ACCOUNT_CONTACT (" +
                    "ACCOUNT_ID INTEGER," +
                    "SERVER_ID INTEGER," +
                    "CONTACT_ACCOUNT_ID INTEGER," +
                    "CONTACT_TYPE TINYINT," +
                    "PRIMARY KEY (ACCOUNT_ID, SERVER_ID, CONTACT_ACCOUNT_ID)" +
                ")"
            );
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public void destroy() throws RepositoryException {
        try {
            executor.query("DROP TABLE ACCOUNT_CONTACT");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public AccountContact add(AccountContact entity) throws RepositoryException {
        utils.update(
            "REPLACE INTO ACCOUNT_CONTACT (ACCOUNT_ID, SERVER_ID, CONTACT_ACCOUNT_ID, CONTACT_TYPE) VALUES (?, ?, ?, ?)",
            stmt -> {
                stmt.setInt(1, entity.accountId());
                stmt.setInt(2, entity.serverId());
                stmt.setInt(3, entity.contactAccountId());
                stmt.setInt(4, entity.type().ordinal());
            }
        );

        return entity;
    }

    @Override
    public void delete(AccountContact entity) throws RepositoryException {
        final int count = utils.update(
            "DELETE FROM ACCOUNT_CONTACT WHERE ACCOUNT_ID = ? AND SERVER_ID = ? AND CONTACT_ACCOUNT_ID = ?",
            stmt -> {
                stmt.setInt(1, entity.accountId());
                stmt.setInt(2, entity.serverId());
                stmt.setInt(3, entity.contactAccountId());
            }
        );

        if (count != 1) {
            throw new EntityNotFoundException();
        }
    }

    @Override
    public AccountContact get(AccountContact entity) throws RepositoryException {
        return utils.findOne(
            "SELECT * FROM ACCOUNT_CONTACT WHERE ACCOUNT_ID = ? AND SERVER_ID = ? AND CONTACT_ACCOUNT_ID = ?",
            stmt -> {
                stmt.setInt(1, entity.accountId());
                stmt.setInt(2, entity.serverId());
                stmt.setInt(3, entity.contactAccountId());
            }
        );
    }

    @Override
    public boolean has(AccountContact entity) throws RepositoryException {
        return utils.aggregate(
            "SELECT COUNT(*) FROM ACCOUNT_CONTACT WHERE ACCOUNT_ID = ? AND SERVER_ID = ? AND CONTACT_ACCOUNT_ID = ?",
            stmt -> {
                stmt.setInt(1, entity.accountId());
                stmt.setInt(2, entity.serverId());
                stmt.setInt(3, entity.contactAccountId());
            }
        ) > 0;
    }

    @Override
    public Collection<AccountContact> byAccount(int accountId, int serverId) {
        return utils.findAll(
            "SELECT * FROM ACCOUNT_CONTACT WHERE ACCOUNT_ID = ? AND SERVER_ID = ?",
            stmt -> {
                stmt.setInt(1, accountId);
                stmt.setInt(2, serverId);
            }
        );
    }

    private static class Loader implements RepositoryUtils.Loader<AccountContact> {
        @Override
        public AccountContact create(Record record) throws SQLException {
            return new AccountContact(
                record.getInt("ACCOUNT_ID"),
                record.getInt("SERVER_ID"),
                record.getInt("CONTACT_ACCOUNT_ID"),
                record.getArrayValue("CONTACT_TYPE", TYPES)
            );
        }

        @Override
        public AccountContact fillKeys(AccountContact entity, ResultSet keys) throws SQLException {
            throw new UnsupportedOperationException();
        }
    }
}
