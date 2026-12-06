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
import fr.quatrevieux.araknemu.data.world.entity.quest.QuestObjective;
import fr.quatrevieux.araknemu.data.world.repository.quest.QuestObjectiveRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;

/**
 * SQL implementation of the quest objective repository
 *
 * Parameters are stored as a list of values separated by a comma
 * The condition uses the syntax of the player conditions (empty to be always applicable)
 */
final class SqlQuestObjectiveRepository implements QuestObjectiveRepository {
    private final QueryExecutor executor;
    private final RepositoryUtils<QuestObjective> utils;

    public SqlQuestObjectiveRepository(QueryExecutor executor) {
        this.executor = executor;
        this.utils = new RepositoryUtils<>(this.executor, new Loader());
    }

    @Override
    public void initialize() throws RepositoryException {
        try {
            executor.query(
                "CREATE TABLE QUEST_OBJECTIVE (" +
                    "OBJECTIVE_ID INTEGER PRIMARY KEY," +
                    "OBJECTIVE_TYPE INTEGER NOT NULL," +
                    "PARAMETERS TEXT NOT NULL," +
                    "CONDITIONS TEXT NOT NULL DEFAULT ''" +
                ")"
            );
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public void destroy() throws RepositoryException {
        try {
            executor.query("DROP TABLE QUEST_OBJECTIVE");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public QuestObjective get(QuestObjective entity) throws RepositoryException {
        return utils.findOne(
            "SELECT * FROM QUEST_OBJECTIVE WHERE OBJECTIVE_ID = ?",
            stmt -> stmt.setInt(1, entity.id())
        );
    }

    @Override
    public boolean has(QuestObjective entity) throws RepositoryException {
        return utils.aggregate(
            "SELECT COUNT(*) FROM QUEST_OBJECTIVE WHERE OBJECTIVE_ID = ?",
            stmt -> stmt.setInt(1, entity.id())
        ) > 0;
    }

    @Override
    public Collection<QuestObjective> all() {
        return utils.findAll("SELECT * FROM QUEST_OBJECTIVE");
    }

    private static class Loader implements RepositoryUtils.Loader<QuestObjective> {
        @Override
        public QuestObjective create(Record record) throws SQLException {
            final String parameters = record.getString("PARAMETERS");

            return new QuestObjective(
                record.getInt("OBJECTIVE_ID"),
                record.getInt("OBJECTIVE_TYPE"),
                parameters.isEmpty() ? new String[0] : parameters.split(",", -1),
                record.getString("CONDITIONS")
            );
        }

        @Override
        public QuestObjective fillKeys(QuestObjective entity, ResultSet keys) {
            throw new RepositoryException("Read-only entity");
        }
    }
}
