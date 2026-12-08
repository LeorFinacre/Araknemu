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
import fr.quatrevieux.araknemu.data.world.entity.job.JobSkill;
import fr.quatrevieux.araknemu.data.world.repository.job.JobSkillRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;

/**
 * SQL implementation of the job skill repository
 */
final class SqlJobSkillRepository implements JobSkillRepository {
    private final QueryExecutor executor;
    private final RepositoryUtils<JobSkill> utils;

    public SqlJobSkillRepository(QueryExecutor executor) {
        this.executor = executor;
        this.utils = new RepositoryUtils<>(this.executor, new Loader());
    }

    @Override
    public void initialize() throws RepositoryException {
        try {
            executor.query(
                "CREATE TABLE JOB_SKILL (" +
                    "SKILL_ID INTEGER PRIMARY KEY," +
                    "JOB_ID INTEGER NOT NULL," +
                    "HARVESTED_ITEM_ID INTEGER NOT NULL DEFAULT 0," +
                    "MIN_LEVEL INTEGER NOT NULL DEFAULT 1" +
                ")"
            );
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public void destroy() throws RepositoryException {
        try {
            executor.query("DROP TABLE JOB_SKILL");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public JobSkill get(JobSkill entity) throws RepositoryException {
        return utils.findOne(
            "SELECT * FROM JOB_SKILL WHERE SKILL_ID = ?",
            stmt -> stmt.setInt(1, entity.id())
        );
    }

    @Override
    public boolean has(JobSkill entity) throws RepositoryException {
        return utils.aggregate(
            "SELECT COUNT(*) FROM JOB_SKILL WHERE SKILL_ID = ?",
            stmt -> stmt.setInt(1, entity.id())
        ) > 0;
    }

    @Override
    public Collection<JobSkill> all() {
        return utils.findAll("SELECT * FROM JOB_SKILL");
    }

    private static class Loader implements RepositoryUtils.Loader<JobSkill> {
        @Override
        public JobSkill create(Record record) throws SQLException {
            return new JobSkill(
                record.getInt("SKILL_ID"),
                record.getInt("JOB_ID"),
                record.getInt("HARVESTED_ITEM_ID"),
                record.getPositiveInt("MIN_LEVEL")
            );
        }

        @Override
        public JobSkill fillKeys(JobSkill entity, ResultSet keys) {
            throw new RepositoryException("Read-only entity");
        }
    }
}
