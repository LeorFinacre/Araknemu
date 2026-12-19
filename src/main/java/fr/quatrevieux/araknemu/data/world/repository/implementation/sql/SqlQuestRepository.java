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
import fr.quatrevieux.araknemu.data.world.entity.quest.Quest;
import fr.quatrevieux.araknemu.data.world.repository.quest.QuestRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;

/**
 * SQL implementation of the quest repository
 *
 * Steps are stored as a list of ids separated by a comma, in the order of completion
 */
final class SqlQuestRepository implements QuestRepository {
    private final QueryExecutor executor;
    private final RepositoryUtils<Quest> utils;

    public SqlQuestRepository(QueryExecutor executor) {
        this.executor = executor;
        this.utils = new RepositoryUtils<>(this.executor, new Loader());
    }

    @Override
    public void initialize() throws RepositoryException {
        try {
            executor.query(
                "CREATE TABLE QUEST (" +
                    "QUEST_ID INTEGER PRIMARY KEY," +
                    "STEPS TEXT NOT NULL," +
                    "REPEAT_DELAY INTEGER NOT NULL DEFAULT -1," +
                    "ALIGNMENT_LEVEL INTEGER NOT NULL DEFAULT 0" +
                ")"
            );
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public void destroy() throws RepositoryException {
        try {
            executor.query("DROP TABLE QUEST");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public Quest get(Quest entity) throws RepositoryException {
        return utils.findOne(
            "SELECT * FROM QUEST WHERE QUEST_ID = ?",
            stmt -> stmt.setInt(1, entity.id())
        );
    }

    @Override
    public boolean has(Quest entity) throws RepositoryException {
        return utils.aggregate(
            "SELECT COUNT(*) FROM QUEST WHERE QUEST_ID = ?",
            stmt -> stmt.setInt(1, entity.id())
        ) > 0;
    }

    @Override
    public Collection<Quest> all() {
        return utils.findAll("SELECT * FROM QUEST");
    }

    private static class Loader implements RepositoryUtils.Loader<Quest> {
        @Override
        public Quest create(Record record) throws SQLException {
            return new Quest(
                record.getInt("QUEST_ID"),
                record.getIntArray("STEPS", ','),
                record.getInt("REPEAT_DELAY"),
                record.getNonNegativeInt("ALIGNMENT_LEVEL")
            );
        }

        @Override
        public Quest fillKeys(Quest entity, ResultSet keys) {
            throw new RepositoryException("Read-only entity");
        }
    }
}
