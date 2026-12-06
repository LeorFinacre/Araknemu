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
import fr.quatrevieux.araknemu.data.world.entity.quest.QuestStep;
import fr.quatrevieux.araknemu.data.world.repository.quest.QuestStepRepository;
import org.checkerframework.checker.index.qual.Positive;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * SQL implementation of the quest step repository
 *
 * Objectives, emotes, jobs and spells are stored as a list of ids separated by a comma, and items as "[item template id]:[quantity]" pairs
 */
final class SqlQuestStepRepository implements QuestStepRepository {
    private final QueryExecutor executor;
    private final RepositoryUtils<QuestStep> utils;

    public SqlQuestStepRepository(QueryExecutor executor) {
        this.executor = executor;
        this.utils = new RepositoryUtils<>(this.executor, new Loader());
    }

    @Override
    public void initialize() throws RepositoryException {
        try {
            executor.query(
                "CREATE TABLE QUEST_STEP (" +
                    "STEP_ID INTEGER PRIMARY KEY," +
                    "OBJECTIVES TEXT NOT NULL," +
                    "EXPERIENCE BIGINT NOT NULL DEFAULT 0," +
                    "KAMAS BIGINT NOT NULL DEFAULT 0," +
                    "ITEMS TEXT NOT NULL," +
                    "EMOTES TEXT NOT NULL," +
                    "JOBS TEXT NOT NULL," +
                    "SPELLS TEXT NOT NULL," +
                    "SEQUENTIAL INTEGER NOT NULL DEFAULT 0" +
                ")"
            );
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public void destroy() throws RepositoryException {
        try {
            executor.query("DROP TABLE QUEST_STEP");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public QuestStep get(QuestStep entity) throws RepositoryException {
        return utils.findOne(
            "SELECT * FROM QUEST_STEP WHERE STEP_ID = ?",
            stmt -> stmt.setInt(1, entity.id())
        );
    }

    @Override
    public boolean has(QuestStep entity) throws RepositoryException {
        return utils.aggregate(
            "SELECT COUNT(*) FROM QUEST_STEP WHERE STEP_ID = ?",
            stmt -> stmt.setInt(1, entity.id())
        ) > 0;
    }

    @Override
    public Collection<QuestStep> all() {
        return utils.findAll("SELECT * FROM QUEST_STEP");
    }

    private static class Loader implements RepositoryUtils.Loader<QuestStep> {
        @Override
        public QuestStep create(Record record) throws SQLException {
            return new QuestStep(
                record.getInt("STEP_ID"),
                record.getIntArray("OBJECTIVES", ','),
                record.getNonNegativeLong("EXPERIENCE"),
                record.getNonNegativeLong("KAMAS"),
                parseItems(record.getString("ITEMS")),
                record.getIntArray("EMOTES", ','),
                record.getIntArray("JOBS", ','),
                record.getIntArray("SPELLS", ','),
                record.getBoolean("SEQUENTIAL")
            );
        }

        @Override
        public QuestStep fillKeys(QuestStep entity, ResultSet keys) {
            throw new RepositoryException("Read-only entity");
        }

        private static Map<Integer, @Positive Integer> parseItems(String value) {
            final Map<Integer, @Positive Integer> items = new LinkedHashMap<>();

            for (String item : value.split(",")) {
                final String[] parts = item.trim().split(":", 2);

                if (parts.length != 2) {
                    continue;
                }

                final int quantity = Integer.parseInt(parts[1].trim());

                if (quantity > 0) {
                    items.put(Integer.parseInt(parts[0].trim()), quantity);
                }
            }

            return items;
        }
    }
}
