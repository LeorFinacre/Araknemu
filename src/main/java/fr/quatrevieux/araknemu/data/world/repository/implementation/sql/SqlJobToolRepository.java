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
import fr.quatrevieux.araknemu.data.world.entity.job.JobTool;
import fr.quatrevieux.araknemu.data.world.repository.job.JobToolRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;

/**
 * SQL implementation of the job tool repository
 */
final class SqlJobToolRepository implements JobToolRepository {
    private final QueryExecutor executor;
    private final RepositoryUtils<JobTool> utils;

    public SqlJobToolRepository(QueryExecutor executor) {
        this.executor = executor;
        this.utils = new RepositoryUtils<>(this.executor, new Loader());
    }

    @Override
    public void initialize() throws RepositoryException {
        try {
            executor.query(
                "CREATE TABLE JOB_TOOL (" +
                    "JOB_ID INTEGER NOT NULL," +
                    "ITEM_TEMPLATE_ID INTEGER NOT NULL," +
                    "PRIMARY KEY (JOB_ID, ITEM_TEMPLATE_ID)" +
                ")"
            );
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public void destroy() throws RepositoryException {
        try {
            executor.query("DROP TABLE JOB_TOOL");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public JobTool get(JobTool entity) throws RepositoryException {
        return utils.findOne(
            "SELECT * FROM JOB_TOOL WHERE JOB_ID = ? AND ITEM_TEMPLATE_ID = ?",
            stmt -> {
                stmt.setInt(1, entity.jobId());
                stmt.setInt(2, entity.itemTemplateId());
            }
        );
    }

    @Override
    public boolean has(JobTool entity) throws RepositoryException {
        return utils.aggregate(
            "SELECT COUNT(*) FROM JOB_TOOL WHERE JOB_ID = ? AND ITEM_TEMPLATE_ID = ?",
            stmt -> {
                stmt.setInt(1, entity.jobId());
                stmt.setInt(2, entity.itemTemplateId());
            }
        ) > 0;
    }

    @Override
    public Collection<JobTool> all() {
        return utils.findAll("SELECT * FROM JOB_TOOL");
    }

    private static class Loader implements RepositoryUtils.Loader<JobTool> {
        @Override
        public JobTool create(Record record) throws SQLException {
            return new JobTool(
                record.getInt("JOB_ID"),
                record.getInt("ITEM_TEMPLATE_ID")
            );
        }

        @Override
        public JobTool fillKeys(JobTool entity, ResultSet keys) {
            throw new RepositoryException("Read-only entity");
        }
    }
}
