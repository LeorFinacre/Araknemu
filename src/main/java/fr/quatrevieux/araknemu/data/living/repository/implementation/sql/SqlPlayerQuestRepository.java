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
import fr.quatrevieux.araknemu.data.transformer.Transformer;
import fr.quatrevieux.araknemu.data.living.entity.player.PlayerQuest;
import fr.quatrevieux.araknemu.data.living.repository.player.PlayerQuestRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Arrays;
import java.util.Collection;
import java.util.stream.Collectors;

/**
 * SQL implementation of the player quest repository
 *
 * The validated objectives are stored as a list of ids separated by a comma
 */
final class SqlPlayerQuestRepository implements PlayerQuestRepository {
    private final QueryExecutor executor;
    private final Transformer<Instant> instantTransformer;
    private final RepositoryUtils<PlayerQuest> utils;

    public SqlPlayerQuestRepository(QueryExecutor executor, Transformer<Instant> instantTransformer) {
        this.executor = executor;
        this.instantTransformer = instantTransformer;
        this.utils = new RepositoryUtils<>(this.executor, new Loader());
    }

    @Override
    public void initialize() throws RepositoryException {
        try {
            executor.query(
                "CREATE TABLE PLAYER_QUEST (" +
                    "PLAYER_ID INTEGER," +
                    "QUEST_ID INTEGER," +
                    "STEP_ID INTEGER NOT NULL," +
                    "FINISHED INTEGER NOT NULL DEFAULT 0," +
                    "VALIDATED_OBJECTIVES TEXT NOT NULL," +
                    "FINISHED_AT DATETIME NULL DEFAULT NULL," +
                    "PRIMARY KEY (PLAYER_ID, QUEST_ID)" +
                ")"
            );
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public void destroy() throws RepositoryException {
        try {
            executor.query("DROP TABLE PLAYER_QUEST");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public Collection<PlayerQuest> byPlayer(int playerId) {
        return utils.findAll(
            "SELECT * FROM PLAYER_QUEST WHERE PLAYER_ID = ?",
            stmt -> stmt.setInt(1, playerId)
        );
    }

    @Override
    public PlayerQuest add(PlayerQuest entity) throws RepositoryException {
        utils.update(
            "REPLACE INTO PLAYER_QUEST (PLAYER_ID, QUEST_ID, STEP_ID, FINISHED, VALIDATED_OBJECTIVES, FINISHED_AT) VALUES (?, ?, ?, ?, ?, ?)",
            stmt -> {
                stmt.setInt(1, entity.playerId());
                stmt.setInt(2, entity.questId());
                stmt.setInt(3, entity.stepId());
                stmt.setInt(4, entity.finished() ? 1 : 0);
                stmt.setString(5, Arrays.stream(entity.validatedObjectives()).mapToObj(Integer::toString).collect(Collectors.joining(",")));

                final Instant finishedAt = entity.finishedAt();
                stmt.setString(6, finishedAt == null ? null : instantTransformer.serialize(finishedAt));
            }
        );

        return entity;
    }

    @Override
    public void delete(PlayerQuest entity) throws RepositoryException {
        final int count = utils.update(
            "DELETE FROM PLAYER_QUEST WHERE PLAYER_ID = ? AND QUEST_ID = ?",
            stmt -> {
                stmt.setInt(1, entity.playerId());
                stmt.setInt(2, entity.questId());
            }
        );

        if (count != 1) {
            throw new EntityNotFoundException();
        }
    }

    @Override
    public PlayerQuest get(PlayerQuest entity) throws RepositoryException {
        return utils.findOne(
            "SELECT * FROM PLAYER_QUEST WHERE PLAYER_ID = ? AND QUEST_ID = ?",
            stmt -> {
                stmt.setInt(1, entity.playerId());
                stmt.setInt(2, entity.questId());
            }
        );
    }

    @Override
    public boolean has(PlayerQuest entity) throws RepositoryException {
        return utils.aggregate(
            "SELECT COUNT(*) FROM PLAYER_QUEST WHERE PLAYER_ID = ? AND QUEST_ID = ?",
            stmt -> {
                stmt.setInt(1, entity.playerId());
                stmt.setInt(2, entity.questId());
            }
        ) > 0;
    }

    private class Loader implements RepositoryUtils.Loader<PlayerQuest> {
        @Override
        public PlayerQuest create(Record record) throws SQLException {
            return new PlayerQuest(
                record.getInt("PLAYER_ID"),
                record.getInt("QUEST_ID"),
                record.getInt("STEP_ID"),
                record.getInt("FINISHED") != 0,
                record.getIntArray("VALIDATED_OBJECTIVES", ','),
                record.nullableUnserialize("FINISHED_AT", instantTransformer)
            );
        }

        @Override
        public PlayerQuest fillKeys(PlayerQuest entity, ResultSet keys) throws SQLException {
            throw new UnsupportedOperationException();
        }
    }
}
