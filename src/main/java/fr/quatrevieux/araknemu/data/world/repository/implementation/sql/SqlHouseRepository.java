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
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.data.world.entity.environment.House;
import fr.quatrevieux.araknemu.data.world.repository.environment.HouseRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;

/**
 * SQL implementation for houses
 */
final class SqlHouseRepository implements HouseRepository {
    private final QueryExecutor executor;
    private final RepositoryUtils<House> utils;

    public SqlHouseRepository(QueryExecutor executor) {
        this.executor = executor;
        this.utils = new RepositoryUtils<>(this.executor, new Loader());
    }

    @Override
    public void initialize() throws RepositoryException {
        try {
            executor.query(
                "CREATE TABLE HOUSE (" +
                    "HOUSE_ID INTEGER PRIMARY KEY," +
                    "DOORS VARCHAR(255) NOT NULL," +
                    "ENTRANCE_MAP_ID INTEGER NOT NULL," +
                    "ENTRANCE_CELL_ID INTEGER NOT NULL," +
                    "PRICE BIGINT NOT NULL," +
                    "INDOOR_MAPS VARCHAR(255) NOT NULL DEFAULT ''" +
                ")"
            );
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public void destroy() throws RepositoryException {
        try {
            executor.query("DROP TABLE HOUSE");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public House get(House entity) throws RepositoryException {
        return utils.findOne(
            "SELECT * FROM HOUSE WHERE HOUSE_ID = ?",
            stmt -> stmt.setInt(1, entity.id())
        );
    }

    @Override
    public boolean has(House entity) throws RepositoryException {
        return utils.aggregate(
            "SELECT COUNT(*) FROM HOUSE WHERE HOUSE_ID = ?",
            stmt -> stmt.setInt(1, entity.id())
        ) > 0;
    }

    @Override
    public Collection<House> all() {
        return utils.findAll("SELECT * FROM HOUSE");
    }

    private static class Loader implements RepositoryUtils.Loader<House> {
        @Override
        public House create(Record record) throws SQLException {
            return new House(
                record.getNonNegativeInt("HOUSE_ID"),
                parseDoors(record.getString("DOORS")),
                new Position(
                    record.getNonNegativeInt("ENTRANCE_MAP_ID"),
                    record.getNonNegativeInt("ENTRANCE_CELL_ID")
                ),
                record.getNonNegativeLong("PRICE"),
                parseMaps(record.getString("INDOOR_MAPS"))
            );
        }

        @Override
        public House fillKeys(House entity, ResultSet keys) {
            throw new RepositoryException("Read-only entity");
        }

        /**
         * Parse the indoor maps
         * The format is a list of maps ids separated by ","
         */
        private static int[] parseMaps(String value) throws SQLException {
            if (value.trim().isEmpty()) {
                return new int[0];
            }

            final String[] parts = value.split(",");
            final int[] maps = new int[parts.length];

            try {
                for (int i = 0; i < parts.length; ++i) {
                    maps[i] = Integer.parseInt(parts[i].trim());
                }
            } catch (NumberFormatException e) {
                throw new SQLException("Invalid house indoor maps : " + value, e);
            }

            return maps;
        }

        /**
         * Parse the doors positions
         * The format is "mapId,cellId" for each door, separated by ";"
         */
        private static Position[] parseDoors(String value) throws SQLException {
            final String[] parts = value.split(";");
            final Position[] doors = new Position[parts.length];

            for (int i = 0; i < parts.length; ++i) {
                final String[] position = parts[i].split(",", 2);

                if (position.length != 2) {
                    throw new SQLException("Invalid house door : " + parts[i]);
                }

                final int mapId;
                final int cellId;

                try {
                    mapId = Integer.parseInt(position[0].trim());
                    cellId = Integer.parseInt(position[1].trim());
                } catch (NumberFormatException e) {
                    throw new SQLException("Invalid house door : " + parts[i], e);
                }

                if (mapId < 0 || cellId < 0) {
                    throw new SQLException("Invalid house door : " + parts[i]);
                }

                doors[i] = new Position(mapId, cellId);
            }

            return doors;
        }
    }
}
