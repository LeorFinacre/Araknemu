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
import fr.quatrevieux.araknemu.data.world.entity.environment.InteractiveObjectTemplate;
import fr.quatrevieux.araknemu.data.world.repository.environment.InteractiveObjectTemplateRepository;
import org.apache.commons.lang3.StringUtils;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Collection;

/**
 * SQL implementation for interactive objects templates
 */
final class SqlInteractiveObjectTemplateRepository implements InteractiveObjectTemplateRepository {
    private final QueryExecutor executor;
    private final RepositoryUtils<InteractiveObjectTemplate> utils;

    public SqlInteractiveObjectTemplateRepository(QueryExecutor executor) {
        this.executor = executor;
        this.utils = new RepositoryUtils<>(this.executor, new Loader());
    }

    @Override
    public void initialize() throws RepositoryException {
        try {
            executor.query(
                "CREATE TABLE INTERACTIVE_OBJECT (" +
                    "GFX_ID INTEGER PRIMARY KEY," +
                    "OBJECT_NAME VARCHAR(50)," +
                    "SKILLS TEXT," +
                    "DURATION INTEGER," +
                    "RESPAWN INTEGER," +
                    "RESPAWN_MAX INTEGER DEFAULT 0," +
                    "ANIMATION INTEGER" +
                ")"
            );
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public void destroy() throws RepositoryException {
        try {
            executor.query("DROP TABLE INTERACTIVE_OBJECT");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public InteractiveObjectTemplate get(InteractiveObjectTemplate entity) throws RepositoryException {
        return utils.findOne(
            "SELECT * FROM INTERACTIVE_OBJECT WHERE GFX_ID = ?",
            stmt -> stmt.setInt(1, entity.id())
        );
    }

    @Override
    public boolean has(InteractiveObjectTemplate entity) throws RepositoryException {
        return utils.aggregate(
            "SELECT COUNT(*) FROM INTERACTIVE_OBJECT WHERE GFX_ID = ?",
            stmt -> stmt.setInt(1, entity.id())
        ) > 0;
    }

    @Override
    public Collection<InteractiveObjectTemplate> all() {
        return utils.findAll("SELECT * FROM INTERACTIVE_OBJECT");
    }

    private static class Loader implements RepositoryUtils.Loader<InteractiveObjectTemplate> {
        @Override
        public InteractiveObjectTemplate create(Record record) throws SQLException {
            return new InteractiveObjectTemplate(
                record.getNonNegativeInt("GFX_ID"),
                record.getString("OBJECT_NAME"),
                parseSkills(record.getString("SKILLS")),
                record.getNonNegativeInt("DURATION"),
                record.getNonNegativeInt("RESPAWN"),
                record.getNonNegativeInt("RESPAWN_MAX"),
                record.getInt("ANIMATION")
            );
        }

        @Override
        public InteractiveObjectTemplate fillKeys(InteractiveObjectTemplate entity, ResultSet keys) {
            throw new RepositoryException("Read-only entity");
        }

        private static int[] parseSkills(String value) {
            return Arrays.stream(StringUtils.split(value, ','))
                .map(String::trim)
                .mapToInt(Integer::parseInt)
                .toArray()
            ;
        }
    }
}
