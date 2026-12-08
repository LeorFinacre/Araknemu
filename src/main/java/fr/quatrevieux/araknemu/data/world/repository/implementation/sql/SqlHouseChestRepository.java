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
import fr.quatrevieux.araknemu.data.world.entity.environment.HouseChest;
import fr.quatrevieux.araknemu.data.world.repository.environment.HouseChestRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;

/**
 * SQL implementation for house chests
 */
final class SqlHouseChestRepository implements HouseChestRepository {
    private final QueryExecutor executor;
    private final RepositoryUtils<HouseChest> utils;

    public SqlHouseChestRepository(QueryExecutor executor) {
        this.executor = executor;
        this.utils = new RepositoryUtils<>(this.executor, new Loader());
    }

    @Override
    public void initialize() throws RepositoryException {
        try {
            executor.query(
                "CREATE TABLE HOUSE_CHEST (" +
                    "CHEST_ID INTEGER PRIMARY KEY," +
                    "HOUSE_ID INTEGER NOT NULL," +
                    "MAP_ID INTEGER NOT NULL," +
                    "CELL_ID INTEGER NOT NULL" +
                ")"
            );
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public void destroy() throws RepositoryException {
        try {
            executor.query("DROP TABLE HOUSE_CHEST");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public HouseChest get(HouseChest entity) throws RepositoryException {
        return utils.findOne(
            "SELECT * FROM HOUSE_CHEST WHERE CHEST_ID = ?",
            stmt -> stmt.setInt(1, entity.id())
        );
    }

    @Override
    public boolean has(HouseChest entity) throws RepositoryException {
        return utils.aggregate(
            "SELECT COUNT(*) FROM HOUSE_CHEST WHERE CHEST_ID = ?",
            stmt -> stmt.setInt(1, entity.id())
        ) > 0;
    }

    @Override
    public Collection<HouseChest> all() {
        return utils.findAll("SELECT * FROM HOUSE_CHEST");
    }

    private static class Loader implements RepositoryUtils.Loader<HouseChest> {
        @Override
        public HouseChest create(Record record) throws SQLException {
            return new HouseChest(
                record.getNonNegativeInt("CHEST_ID"),
                record.getNonNegativeInt("HOUSE_ID"),
                new Position(
                    record.getNonNegativeInt("MAP_ID"),
                    record.getNonNegativeInt("CELL_ID")
                )
            );
        }

        @Override
        public HouseChest fillKeys(HouseChest entity, ResultSet keys) {
            throw new RepositoryException("Read-only entity");
        }
    }
}
