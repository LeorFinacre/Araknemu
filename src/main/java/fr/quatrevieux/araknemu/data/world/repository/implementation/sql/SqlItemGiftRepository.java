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
import fr.quatrevieux.araknemu.data.world.entity.item.ItemGift;
import fr.quatrevieux.araknemu.data.world.repository.item.ItemGiftRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;

/**
 * SQL implementation for the items obtained by opening a gift
 */
final class SqlItemGiftRepository implements ItemGiftRepository {
    private final QueryExecutor executor;
    private final RepositoryUtils<ItemGift> utils;

    public SqlItemGiftRepository(QueryExecutor executor) {
        this.executor = executor;
        this.utils = new RepositoryUtils<>(this.executor, new Loader());
    }

    @Override
    public void initialize() throws RepositoryException {
        try {
            executor.query(
                "CREATE TABLE ITEM_GIFT (" +
                    "GIFT_ID INTEGER," +
                    "ITEM_TEMPLATE_ID INTEGER," +
                    "WEIGHT INTEGER," +
                    "PRIMARY KEY (GIFT_ID, ITEM_TEMPLATE_ID)" +
                ")"
            );
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public void destroy() throws RepositoryException {
        try {
            executor.query("DROP TABLE ITEM_GIFT");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public ItemGift get(ItemGift entity) throws RepositoryException {
        return utils.findOne(
            "SELECT * FROM ITEM_GIFT WHERE GIFT_ID = ? AND ITEM_TEMPLATE_ID = ?",
            stmt -> {
                stmt.setInt(1, entity.giftId());
                stmt.setInt(2, entity.itemTemplateId());
            }
        );
    }

    @Override
    public boolean has(ItemGift entity) throws RepositoryException {
        return utils.aggregate(
            "SELECT COUNT(*) FROM ITEM_GIFT WHERE GIFT_ID = ? AND ITEM_TEMPLATE_ID = ?",
            stmt -> {
                stmt.setInt(1, entity.giftId());
                stmt.setInt(2, entity.itemTemplateId());
            }
        ) > 0;
    }

    @Override
    public Collection<ItemGift> all() {
        return utils.findAll("SELECT * FROM ITEM_GIFT");
    }

    private static class Loader implements RepositoryUtils.Loader<ItemGift> {
        @Override
        public ItemGift create(Record record) throws SQLException {
            return new ItemGift(
                record.getInt("GIFT_ID"),
                record.getInt("ITEM_TEMPLATE_ID"),
                record.getPositiveInt("WEIGHT")
            );
        }

        @Override
        public ItemGift fillKeys(ItemGift entity, ResultSet keys) {
            throw new RepositoryException("Read-only entity");
        }
    }
}
