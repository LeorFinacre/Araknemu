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
import fr.quatrevieux.araknemu.data.living.entity.player.PlayerJob;
import fr.quatrevieux.araknemu.data.living.repository.player.PlayerJobRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;

/**
 * SQL implementation of the player job repository
 */
final class SqlPlayerJobRepository implements PlayerJobRepository {
    private final QueryExecutor executor;
    private final RepositoryUtils<PlayerJob> utils;

    public SqlPlayerJobRepository(QueryExecutor executor) {
        this.executor = executor;
        this.utils = new RepositoryUtils<>(this.executor, new Loader());
    }

    @Override
    public void initialize() throws RepositoryException {
        try {
            executor.query(
                "CREATE TABLE PLAYER_JOB (" +
                    "PLAYER_ID INTEGER," +
                    "JOB_ID INTEGER," +
                    "EXPERIENCE BIGINT NOT NULL DEFAULT 0," +
                    "OPTIONS INTEGER NOT NULL DEFAULT 0," +
                    "MIN_SLOTS INTEGER NOT NULL DEFAULT 2," +
                    "PRIMARY KEY (PLAYER_ID, JOB_ID)" +
                ")"
            );
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public void destroy() throws RepositoryException {
        try {
            executor.query("DROP TABLE PLAYER_JOB");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public Collection<PlayerJob> byPlayer(int playerId) {
        return utils.findAll(
            "SELECT * FROM PLAYER_JOB WHERE PLAYER_ID = ?",
            stmt -> stmt.setInt(1, playerId)
        );
    }

    @Override
    public PlayerJob add(PlayerJob entity) throws RepositoryException {
        utils.update(
            "REPLACE INTO PLAYER_JOB (PLAYER_ID, JOB_ID, EXPERIENCE, OPTIONS, MIN_SLOTS) VALUES (?, ?, ?, ?, ?)",
            stmt -> {
                stmt.setInt(1, entity.playerId());
                stmt.setInt(2, entity.jobId());
                stmt.setLong(3, entity.experience());
                stmt.setInt(4, entity.options());
                stmt.setInt(5, entity.minSlots());
            }
        );

        return entity;
    }

    @Override
    public void delete(PlayerJob entity) throws RepositoryException {
        final int count = utils.update(
            "DELETE FROM PLAYER_JOB WHERE PLAYER_ID = ? AND JOB_ID = ?",
            stmt -> {
                stmt.setInt(1, entity.playerId());
                stmt.setInt(2, entity.jobId());
            }
        );

        if (count != 1) {
            throw new EntityNotFoundException();
        }
    }

    @Override
    public PlayerJob get(PlayerJob entity) throws RepositoryException {
        return utils.findOne(
            "SELECT * FROM PLAYER_JOB WHERE PLAYER_ID = ? AND JOB_ID = ?",
            stmt -> {
                stmt.setInt(1, entity.playerId());
                stmt.setInt(2, entity.jobId());
            }
        );
    }

    @Override
    public boolean has(PlayerJob entity) throws RepositoryException {
        return utils.aggregate(
            "SELECT COUNT(*) FROM PLAYER_JOB WHERE PLAYER_ID = ? AND JOB_ID = ?",
            stmt -> {
                stmt.setInt(1, entity.playerId());
                stmt.setInt(2, entity.jobId());
            }
        ) > 0;
    }

    private static class Loader implements RepositoryUtils.Loader<PlayerJob> {
        @Override
        public PlayerJob create(Record record) throws SQLException {
            return new PlayerJob(
                record.getInt("PLAYER_ID"),
                record.getInt("JOB_ID"),
                record.getNonNegativeLong("EXPERIENCE"),
                record.getInt("OPTIONS"),
                record.getInt("MIN_SLOTS")
            );
        }

        @Override
        public PlayerJob fillKeys(PlayerJob entity, ResultSet keys) throws SQLException {
            throw new UnsupportedOperationException();
        }
    }
}
