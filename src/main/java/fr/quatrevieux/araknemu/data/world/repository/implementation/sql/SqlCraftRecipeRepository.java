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
import fr.quatrevieux.araknemu.data.world.entity.job.CraftRecipe;
import fr.quatrevieux.araknemu.data.world.repository.job.CraftRecipeRepository;
import org.checkerframework.checker.index.qual.Positive;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * SQL implementation of the craft recipe repository
 *
 * Ingredients are stored as "[item template id]:[quantity]" pairs, separated by a comma
 */
final class SqlCraftRecipeRepository implements CraftRecipeRepository {
    private final QueryExecutor executor;
    private final RepositoryUtils<CraftRecipe> utils;

    public SqlCraftRecipeRepository(QueryExecutor executor) {
        this.executor = executor;
        this.utils = new RepositoryUtils<>(this.executor, new Loader());
    }

    @Override
    public void initialize() throws RepositoryException {
        try {
            executor.query(
                "CREATE TABLE CRAFT_RECIPE (" +
                    "SKILL_ID INTEGER NOT NULL," +
                    "ITEM_TEMPLATE_ID INTEGER NOT NULL," +
                    "INGREDIENTS TEXT NOT NULL," +
                    "PRIMARY KEY (SKILL_ID, ITEM_TEMPLATE_ID)" +
                ")"
            );
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public void destroy() throws RepositoryException {
        try {
            executor.query("DROP TABLE CRAFT_RECIPE");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public CraftRecipe get(CraftRecipe entity) throws RepositoryException {
        return utils.findOne(
            "SELECT * FROM CRAFT_RECIPE WHERE SKILL_ID = ? AND ITEM_TEMPLATE_ID = ?",
            stmt -> {
                stmt.setInt(1, entity.skillId());
                stmt.setInt(2, entity.itemTemplateId());
            }
        );
    }

    @Override
    public boolean has(CraftRecipe entity) throws RepositoryException {
        return utils.aggregate(
            "SELECT COUNT(*) FROM CRAFT_RECIPE WHERE SKILL_ID = ? AND ITEM_TEMPLATE_ID = ?",
            stmt -> {
                stmt.setInt(1, entity.skillId());
                stmt.setInt(2, entity.itemTemplateId());
            }
        ) > 0;
    }

    @Override
    public Collection<CraftRecipe> all() {
        return utils.findAll("SELECT * FROM CRAFT_RECIPE");
    }

    private static class Loader implements RepositoryUtils.Loader<CraftRecipe> {
        @Override
        public CraftRecipe create(Record record) throws SQLException {
            return new CraftRecipe(
                record.getInt("SKILL_ID"),
                record.getInt("ITEM_TEMPLATE_ID"),
                parseIngredients(record.getString("INGREDIENTS"))
            );
        }

        @Override
        public CraftRecipe fillKeys(CraftRecipe entity, ResultSet keys) {
            throw new RepositoryException("Read-only entity");
        }

        private static Map<Integer, @Positive Integer> parseIngredients(String value) {
            final Map<Integer, @Positive Integer> ingredients = new LinkedHashMap<>();

            for (String ingredient : value.split(",")) {
                final String[] parts = ingredient.trim().split(":", 2);

                if (parts.length != 2) {
                    continue;
                }

                final int quantity = Integer.parseInt(parts[1].trim());

                if (quantity > 0) {
                    ingredients.put(Integer.parseInt(parts[0].trim()), quantity);
                }
            }

            return ingredients;
        }
    }
}
