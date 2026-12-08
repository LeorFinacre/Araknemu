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

package fr.quatrevieux.araknemu.data.living.repository.implementation.sql;

import fr.quatrevieux.araknemu.core.dbal.executor.QueryExecutor;
import fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException;
import fr.quatrevieux.araknemu.core.dbal.repository.Record;
import fr.quatrevieux.araknemu.core.dbal.repository.RepositoryException;
import fr.quatrevieux.araknemu.core.dbal.repository.RepositoryUtils;
import fr.quatrevieux.araknemu.data.living.entity.marketplace.MarketplaceItem;
import fr.quatrevieux.araknemu.data.living.repository.marketplace.MarketplaceItemRepository;
import fr.quatrevieux.araknemu.data.transformer.Transformer;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import org.checkerframework.checker.index.qual.Positive;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Collection;
import java.util.List;

/**
 * SQL implementation of the marketplace items repository
 */
final class SqlMarketplaceItemRepository implements MarketplaceItemRepository {
    private final QueryExecutor executor;
    private final RepositoryUtils<MarketplaceItem> utils;
    private final Transformer<List<ItemTemplateEffectEntry>> effectsTransformer;
    private final Transformer<Instant> instantTransformer;

    public SqlMarketplaceItemRepository(QueryExecutor executor, Transformer<List<ItemTemplateEffectEntry>> effectsTransformer, Transformer<Instant> instantTransformer) {
        this.executor = executor;
        this.effectsTransformer = effectsTransformer;
        this.instantTransformer = instantTransformer;
        this.utils = new RepositoryUtils<>(this.executor, new Loader());
    }

    @Override
    public void initialize() throws RepositoryException {
        try {
            executor.query(
                "CREATE TABLE MARKETPLACE_ITEM (" +
                    "MARKETPLACE_ITEM_ID INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "MARKETPLACE_ID INTEGER NOT NULL," +
                    "ACCOUNT_ID INTEGER NOT NULL," +
                    "SERVER_ID INTEGER NOT NULL," +
                    "ITEM_TEMPLATE_ID INTEGER NOT NULL," +
                    "ITEM_EFFECTS TEXT," +
                    "QUANTITY INTEGER NOT NULL," +
                    "PRICE BIGINT NOT NULL," +
                    "LISTED_AT DATETIME NOT NULL," +
                    "STATE INTEGER NOT NULL" +
                ")"
            );
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public void destroy() throws RepositoryException {
        try {
            executor.query("DROP TABLE MARKETPLACE_ITEM");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public MarketplaceItem add(MarketplaceItem entity) throws RepositoryException {
        return utils.update(
            "INSERT INTO MARKETPLACE_ITEM " +
                "(MARKETPLACE_ID, ACCOUNT_ID, SERVER_ID, ITEM_TEMPLATE_ID, ITEM_EFFECTS, QUANTITY, PRICE, LISTED_AT, STATE) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
            stmt -> {
                stmt.setInt(1,    entity.marketplaceId());
                stmt.setInt(2,    entity.accountId());
                stmt.setInt(3,    entity.serverId());
                stmt.setInt(4,    entity.itemTemplateId());
                stmt.setString(5, effectsTransformer.serialize(entity.effects()));
                stmt.setInt(6,    entity.quantity());
                stmt.setLong(7,   entity.price());
                stmt.setString(8, instantTransformer.serialize(entity.listedAt()));
                stmt.setInt(9,    entity.state().ordinal());
            },
            entity
        );
    }

    @Override
    public void update(MarketplaceItem item) {
        final int count = utils.update(
            "UPDATE MARKETPLACE_ITEM SET STATE = ? WHERE MARKETPLACE_ITEM_ID = ?",
            stmt -> {
                stmt.setInt(1, item.state().ordinal());
                stmt.setInt(2, item.id());
            }
        );

        if (count != 1) {
            throw new EntityNotFoundException();
        }
    }

    @Override
    public void delete(MarketplaceItem entity) throws RepositoryException {
        final int count = utils.update(
            "DELETE FROM MARKETPLACE_ITEM WHERE MARKETPLACE_ITEM_ID = ?",
            stmt -> stmt.setInt(1, entity.id())
        );

        if (count != 1) {
            throw new EntityNotFoundException();
        }
    }

    @Override
    public MarketplaceItem get(MarketplaceItem entity) throws RepositoryException {
        return utils.findOne(
            "SELECT * FROM MARKETPLACE_ITEM WHERE MARKETPLACE_ITEM_ID = ?",
            stmt -> stmt.setInt(1, entity.id())
        );
    }

    @Override
    public boolean has(MarketplaceItem entity) throws RepositoryException {
        return utils.aggregate(
            "SELECT COUNT(*) FROM MARKETPLACE_ITEM WHERE MARKETPLACE_ITEM_ID = ?",
            stmt -> stmt.setInt(1, entity.id())
        ) > 0;
    }

    @Override
    public Collection<MarketplaceItem> byServer(int serverId) {
        return utils.findAll(
            "SELECT * FROM MARKETPLACE_ITEM WHERE SERVER_ID = ? ORDER BY MARKETPLACE_ITEM_ID",
            stmt -> stmt.setInt(1, serverId)
        );
    }

    private class Loader implements RepositoryUtils.Loader<MarketplaceItem> {
        @Override
        public MarketplaceItem create(Record record) throws SQLException {
            return new MarketplaceItem(
                record.getInt("MARKETPLACE_ITEM_ID"),
                record.getInt("MARKETPLACE_ID"),
                record.getInt("ACCOUNT_ID"),
                record.getInt("SERVER_ID"),
                record.getInt("ITEM_TEMPLATE_ID"),
                record.unserialize("ITEM_EFFECTS", effectsTransformer),
                record.getPositiveInt("QUANTITY"),
                positive(record.getNonNegativeLong("PRICE")),
                record.unserialize("LISTED_AT", instantTransformer),
                record.getArrayValue("STATE", MarketplaceItem.State.values())
            );
        }

        @Override
        public MarketplaceItem fillKeys(MarketplaceItem entity, ResultSet keys) throws SQLException {
            return entity.withId(keys.getInt(1));
        }

        @SuppressWarnings("return") // A price is always positive
        private @Positive long positive(long value) {
            return Math.max(value, 1);
        }
    }
}
