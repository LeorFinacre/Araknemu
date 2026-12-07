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
import fr.quatrevieux.araknemu.data.world.entity.environment.npc.MarketplaceBotPrice;
import fr.quatrevieux.araknemu.data.world.repository.environment.npc.MarketplaceBotPriceRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;

/**
 * SQL implementation of the marketplace bot prices repository
 */
final class SqlMarketplaceBotPriceRepository implements MarketplaceBotPriceRepository {
    private final QueryExecutor executor;
    private final RepositoryUtils<MarketplaceBotPrice> utils;

    public SqlMarketplaceBotPriceRepository(QueryExecutor executor) {
        this.executor = executor;
        this.utils = new RepositoryUtils<>(this.executor, new Loader());
    }

    @Override
    public void initialize() throws RepositoryException {
        try {
            executor.query(
                "CREATE TABLE MARKETPLACE_BOT_PRICE (" +
                    "ITEM_TEMPLATE_ID INTEGER PRIMARY KEY," +
                    "PRICE INTEGER NOT NULL" +
                ")"
            );
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public void destroy() throws RepositoryException {
        try {
            executor.query("DROP TABLE MARKETPLACE_BOT_PRICE");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public MarketplaceBotPrice get(MarketplaceBotPrice entity) throws RepositoryException {
        return utils.findOne(
            "SELECT * FROM MARKETPLACE_BOT_PRICE WHERE ITEM_TEMPLATE_ID = ?",
            stmt -> stmt.setInt(1, entity.itemTemplateId())
        );
    }

    @Override
    public boolean has(MarketplaceBotPrice entity) throws RepositoryException {
        return utils.aggregate(
            "SELECT COUNT(*) FROM MARKETPLACE_BOT_PRICE WHERE ITEM_TEMPLATE_ID = ?",
            stmt -> stmt.setInt(1, entity.itemTemplateId())
        ) > 0;
    }

    @Override
    public Collection<MarketplaceBotPrice> all() {
        return utils.findAll("SELECT * FROM MARKETPLACE_BOT_PRICE WHERE PRICE > 0");
    }

    private static class Loader implements RepositoryUtils.Loader<MarketplaceBotPrice> {
        @Override
        public MarketplaceBotPrice create(Record record) throws SQLException {
            return new MarketplaceBotPrice(
                record.getInt("ITEM_TEMPLATE_ID"),
                Math.max(record.getLong("PRICE"), 1)
            );
        }

        @Override
        public MarketplaceBotPrice fillKeys(MarketplaceBotPrice entity, ResultSet keys) {
            throw new RepositoryException("Read-only entity");
        }
    }
}
