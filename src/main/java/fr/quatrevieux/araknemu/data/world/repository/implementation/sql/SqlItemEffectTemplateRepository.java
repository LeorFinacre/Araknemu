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
import fr.quatrevieux.araknemu.data.constant.Characteristic;
import fr.quatrevieux.araknemu.data.constant.EffectType;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemEffectTemplate;
import fr.quatrevieux.araknemu.data.world.repository.item.ItemEffectTemplateRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;

/**
 * SQL implementation for items effects data
 */
final class SqlItemEffectTemplateRepository implements ItemEffectTemplateRepository {
    private final QueryExecutor executor;
    private final RepositoryUtils<ItemEffectTemplate> utils;

    public SqlItemEffectTemplateRepository(QueryExecutor executor) {
        this.executor = executor;
        this.utils = new RepositoryUtils<>(this.executor, new Loader());
    }

    @Override
    public void initialize() throws RepositoryException {
        try {
            executor.query(
                "CREATE TABLE ITEM_EFFECT (" +
                    "EFFECT_ID INTEGER PRIMARY KEY," +
                    "EFFECT_TYPE VARCHAR(16) NOT NULL," +
                    "CHARACTERISTIC VARCHAR(40) NULL," +
                    "MULTIPLIER INTEGER NOT NULL DEFAULT 0," +
                    "EFFECT_DESCRIPTION VARCHAR(255) NOT NULL DEFAULT ''" +
                ")"
            );
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public void destroy() throws RepositoryException {
        try {
            executor.query("DROP TABLE ITEM_EFFECT");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public ItemEffectTemplate get(ItemEffectTemplate entity) throws RepositoryException {
        return utils.findOne(
            "SELECT * FROM ITEM_EFFECT WHERE EFFECT_ID = ?",
            stmt -> stmt.setInt(1, entity.id())
        );
    }

    @Override
    public boolean has(ItemEffectTemplate entity) throws RepositoryException {
        return utils.aggregate(
            "SELECT COUNT(*) FROM ITEM_EFFECT WHERE EFFECT_ID = ?",
            stmt -> stmt.setInt(1, entity.id())
        ) > 0;
    }

    @Override
    public Collection<ItemEffectTemplate> load() {
        return utils.findAll("SELECT * FROM ITEM_EFFECT");
    }

    private static class Loader implements RepositoryUtils.Loader<ItemEffectTemplate> {
        @Override
        public ItemEffectTemplate create(Record record) throws SQLException {
            final String characteristic = record.getNullableString("CHARACTERISTIC");

            return new ItemEffectTemplate(
                record.getInt("EFFECT_ID"),
                EffectType.valueOf(record.getString("EFFECT_TYPE")),
                characteristic == null || characteristic.isEmpty() ? null : Characteristic.valueOf(characteristic),
                record.getInt("MULTIPLIER"),
                record.getString("EFFECT_DESCRIPTION")
            );
        }

        @Override
        public ItemEffectTemplate fillKeys(ItemEffectTemplate entity, ResultSet keys) {
            throw new RepositoryException("Read-only entity");
        }
    }
}
