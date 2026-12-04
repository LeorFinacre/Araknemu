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
import fr.quatrevieux.araknemu.data.world.entity.environment.Waypoint;
import fr.quatrevieux.araknemu.data.world.repository.environment.WaypointRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;

/**
 * SQL implementation for waypoints
 */
final class SqlWaypointRepository implements WaypointRepository {
    private final QueryExecutor executor;
    private final RepositoryUtils<Waypoint> utils;

    public SqlWaypointRepository(QueryExecutor executor) {
        this.executor = executor;
        this.utils = new RepositoryUtils<>(this.executor, new Loader());
    }

    @Override
    public void initialize() throws RepositoryException {
        try {
            executor.query(
                "CREATE TABLE WAYPOINT (" +
                    "MAP_ID INTEGER," +
                    "CELL_ID INTEGER," +
                    "WAYPOINT_TYPE VARCHAR(5) NOT NULL," +
                    "PRIMARY KEY (MAP_ID, WAYPOINT_TYPE)" +
                ")"
            );
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public void destroy() throws RepositoryException {
        try {
            executor.query("DROP TABLE WAYPOINT");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public Waypoint get(Waypoint entity) throws RepositoryException {
        return utils.findOne(
            "SELECT * FROM WAYPOINT WHERE MAP_ID = ? AND WAYPOINT_TYPE = ?",
            stmt -> {
                stmt.setInt(1, entity.mapId());
                stmt.setString(2, entity.type().name());
            }
        );
    }

    @Override
    public boolean has(Waypoint entity) throws RepositoryException {
        return utils.aggregate(
            "SELECT COUNT(*) FROM WAYPOINT WHERE MAP_ID = ? AND WAYPOINT_TYPE = ?",
            stmt -> {
                stmt.setInt(1, entity.mapId());
                stmt.setString(2, entity.type().name());
            }
        ) > 0;
    }

    @Override
    public Collection<Waypoint> all() {
        return utils.findAll("SELECT * FROM WAYPOINT");
    }

    private static class Loader implements RepositoryUtils.Loader<Waypoint> {
        @Override
        public Waypoint create(Record record) throws SQLException {
            return new Waypoint(
                record.getNonNegativeInt("MAP_ID"),
                record.getNonNegativeInt("CELL_ID"),
                Waypoint.Type.valueOf(record.getString("WAYPOINT_TYPE").toUpperCase())
            );
        }

        @Override
        public Waypoint fillKeys(Waypoint entity, ResultSet keys) {
            throw new RepositoryException("Read-only entity");
        }
    }
}
