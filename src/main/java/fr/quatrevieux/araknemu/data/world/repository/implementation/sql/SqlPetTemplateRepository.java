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
import fr.quatrevieux.araknemu.data.world.entity.item.PetTemplate;
import fr.quatrevieux.araknemu.data.world.repository.item.PetTemplateRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;

/**
 * SQL implementation of the pets data repository
 */
final class SqlPetTemplateRepository implements PetTemplateRepository {
    private final QueryExecutor executor;
    private final RepositoryUtils<PetTemplate> utils;

    public SqlPetTemplateRepository(QueryExecutor executor) {
        this.executor = executor;
        this.utils = new RepositoryUtils<>(this.executor, new Loader());
    }

    @Override
    public void initialize() throws RepositoryException {
        try {
            executor.query(
                "CREATE TABLE PET_TEMPLATE (" +
                    "PET_TEMPLATE_ID INTEGER PRIMARY KEY," +
                    "GHOST_TEMPLATE_ID INTEGER NOT NULL," +
                    "FOOD_TYPE TINYINT NOT NULL DEFAULT 0," +
                    "MIN_MEAL_INTERVAL INTEGER NOT NULL DEFAULT 0," +
                    "MAX_MEAL_INTERVAL INTEGER NOT NULL DEFAULT 0," +
                    "CAPITAL INTEGER NOT NULL DEFAULT 0," +
                    "GAIN INTEGER NOT NULL DEFAULT 1," +
                    "FOODS TEXT NOT NULL DEFAULT ''" +
                ")"
            );
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public void destroy() throws RepositoryException {
        try {
            executor.query("DROP TABLE PET_TEMPLATE");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public PetTemplate get(PetTemplate entity) throws RepositoryException {
        return utils.findOne(
            "SELECT * FROM PET_TEMPLATE WHERE PET_TEMPLATE_ID = ?",
            stmt -> stmt.setInt(1, entity.id())
        );
    }

    @Override
    public boolean has(PetTemplate entity) throws RepositoryException {
        return utils.aggregate(
            "SELECT COUNT(*) FROM PET_TEMPLATE WHERE PET_TEMPLATE_ID = ?",
            stmt -> stmt.setInt(1, entity.id())
        ) > 0;
    }

    @Override
    public Collection<PetTemplate> all() {
        return utils.findAll("SELECT * FROM PET_TEMPLATE");
    }

    private static class Loader implements RepositoryUtils.Loader<PetTemplate> {
        @Override
        public PetTemplate create(Record record) throws SQLException {
            return new PetTemplate(
                record.getNonNegativeInt("PET_TEMPLATE_ID"),
                record.getNonNegativeInt("GHOST_TEMPLATE_ID"),
                PetTemplate.FoodType.byId(record.getInt("FOOD_TYPE")),
                record.getNonNegativeInt("MIN_MEAL_INTERVAL"),
                record.getNonNegativeInt("MAX_MEAL_INTERVAL"),
                record.getNonNegativeInt("CAPITAL"),
                record.getNonNegativeInt("GAIN"),
                record.getString("FOODS")
            );
        }

        @Override
        public PetTemplate fillKeys(PetTemplate entity, ResultSet keys) {
            throw new RepositoryException("Read-only entity");
        }
    }
}
