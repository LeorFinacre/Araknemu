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
import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.data.world.entity.conquest.ConquestVillage;
import fr.quatrevieux.araknemu.data.world.repository.conquest.ConquestVillageRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Duration;
import java.util.Collection;

/**
 * SQL implementation of the conquest village repository
 */
final class SqlConquestVillageRepository implements ConquestVillageRepository {
    private final QueryExecutor executor;
    private final RepositoryUtils<ConquestVillage> utils;

    public SqlConquestVillageRepository(QueryExecutor executor) {
        this.executor = executor;
        this.utils = new RepositoryUtils<>(this.executor, new Loader());
    }

    @Override
    public void initialize() throws RepositoryException {
        try {
            executor.query(
                "CREATE TABLE CONQUEST_VILLAGE (" +
                    "VILLAGE_ID INTEGER PRIMARY KEY," +
                    "SUBAREAS VARCHAR(255) NOT NULL," +
                    "PRISM_MAP INTEGER NOT NULL," +
                    "PRISM_CELL INTEGER NOT NULL," +
                    "DEFAULT_ALIGNMENT INTEGER NOT NULL," +
                    "RESTRICTED_SUBAREAS VARCHAR(255) NOT NULL DEFAULT ''," +
                    "GATE_MAP INTEGER NOT NULL DEFAULT -1," +
                    "DOOR_DURATION INTEGER NOT NULL DEFAULT 1200" +
                ")"
            );
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public void destroy() throws RepositoryException {
        try {
            executor.query("DROP TABLE CONQUEST_VILLAGE");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public ConquestVillage get(ConquestVillage entity) throws RepositoryException {
        return utils.findOne(
            "SELECT * FROM CONQUEST_VILLAGE WHERE VILLAGE_ID = ?",
            stmt -> stmt.setInt(1, entity.id())
        );
    }

    @Override
    public boolean has(ConquestVillage entity) throws RepositoryException {
        return utils.aggregate(
            "SELECT COUNT(*) FROM CONQUEST_VILLAGE WHERE VILLAGE_ID = ?",
            stmt -> stmt.setInt(1, entity.id())
        ) > 0;
    }

    @Override
    public Collection<ConquestVillage> all() {
        return utils.findAll("SELECT * FROM CONQUEST_VILLAGE");
    }

    private static class Loader implements RepositoryUtils.Loader<ConquestVillage> {
        @Override
        public ConquestVillage create(Record record) throws SQLException {
            return new ConquestVillage(
                record.getInt("VILLAGE_ID"),
                record.getIntArray("SUBAREAS", ','),
                new Position(record.getNonNegativeInt("PRISM_MAP"), record.getNonNegativeInt("PRISM_CELL")),
                Alignment.byId(record.getGTENegativeOneInt("DEFAULT_ALIGNMENT")),
                record.getIntArray("RESTRICTED_SUBAREAS", ','),
                record.getInt("GATE_MAP"),
                Duration.ofSeconds(record.getNonNegativeInt("DOOR_DURATION"))
            );
        }

        @Override
        public ConquestVillage fillKeys(ConquestVillage entity, ResultSet keys) {
            throw new RepositoryException("Read-only entity");
        }
    }
}
