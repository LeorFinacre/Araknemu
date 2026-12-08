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
import fr.quatrevieux.araknemu.data.world.entity.environment.npc.Marketplace;
import fr.quatrevieux.araknemu.data.world.repository.environment.npc.MarketplaceRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;

/**
 * SQL implementation of the marketplace repository
 */
final class SqlMarketplaceRepository implements MarketplaceRepository {
    private final QueryExecutor executor;
    private final RepositoryUtils<Marketplace> utils;

    public SqlMarketplaceRepository(QueryExecutor executor) {
        this.executor = executor;
        this.utils = new RepositoryUtils<>(this.executor, new Loader());
    }

    @Override
    public void initialize() throws RepositoryException {
        try {
            executor.query(
                "CREATE TABLE MARKETPLACE (" +
                    "NPC_TEMPLATE_ID INTEGER PRIMARY KEY," +
                    "ITEM_TYPES VARCHAR(255) NOT NULL," +
                    "TAX DOUBLE NOT NULL," +
                    "MAX_LEVEL INTEGER NOT NULL," +
                    "MAX_ITEMS INTEGER NOT NULL," +
                    "SELL_DURATION INTEGER NOT NULL" +
                ")"
            );
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public void destroy() throws RepositoryException {
        try {
            executor.query("DROP TABLE MARKETPLACE");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public Marketplace get(Marketplace entity) throws RepositoryException {
        return utils.findOne(
            "SELECT * FROM MARKETPLACE WHERE NPC_TEMPLATE_ID = ?",
            stmt -> stmt.setInt(1, entity.npcTemplateId())
        );
    }

    @Override
    public boolean has(Marketplace entity) throws RepositoryException {
        return utils.aggregate(
            "SELECT COUNT(*) FROM MARKETPLACE WHERE NPC_TEMPLATE_ID = ?",
            stmt -> stmt.setInt(1, entity.npcTemplateId())
        ) > 0;
    }

    @Override
    public Collection<Marketplace> all() {
        return utils.findAll("SELECT * FROM MARKETPLACE");
    }

    private static class Loader implements RepositoryUtils.Loader<Marketplace> {
        @Override
        public Marketplace create(Record record) throws SQLException {
            return new Marketplace(
                record.getInt("NPC_TEMPLATE_ID"),
                record.getIntArray("ITEM_TYPES", ','),
                record.getDouble("TAX"),
                record.getPositiveInt("MAX_LEVEL"),
                record.getNonNegativeInt("MAX_ITEMS"),
                record.getPositiveInt("SELL_DURATION")
            );
        }

        @Override
        public Marketplace fillKeys(Marketplace entity, ResultSet keys) {
            throw new RepositoryException("Read-only entity");
        }
    }
}
