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
import fr.quatrevieux.araknemu.data.living.entity.guild.TaxCollector;
import fr.quatrevieux.araknemu.data.living.entity.guild.TaxCollectorItem;
import fr.quatrevieux.araknemu.data.living.repository.guild.TaxCollectorItemRepository;
import fr.quatrevieux.araknemu.data.transformer.Transformer;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;
import java.util.List;

/**
 * SQL implementation of {@link TaxCollectorItemRepository}
 */
final class SqlTaxCollectorItemRepository implements TaxCollectorItemRepository {
    private final QueryExecutor executor;
    private final RepositoryUtils<TaxCollectorItem> utils;
    private final Transformer<List<ItemTemplateEffectEntry>> effectsTransformer;

    public SqlTaxCollectorItemRepository(QueryExecutor executor, Transformer<List<ItemTemplateEffectEntry>> effectsTransformer) {
        this.executor = executor;
        this.effectsTransformer = effectsTransformer;
        this.utils = new RepositoryUtils<>(this.executor, new Loader());
    }

    @Override
    public void initialize() throws RepositoryException {
        try {
            executor.query(
                "CREATE TABLE TAX_COLLECTOR_ITEM (" +
                    "TAX_COLLECTOR_ID INTEGER," +
                    "ITEM_ENTRY_ID INTEGER," +
                    "ITEM_TEMPLATE_ID INTEGER," +
                    "ITEM_EFFECTS TEXT," +
                    "QUANTITY SMALLINT," +
                    "PRIMARY KEY (TAX_COLLECTOR_ID, ITEM_ENTRY_ID)" +
                ")"
            );
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public void destroy() throws RepositoryException {
        try {
            executor.query("DROP TABLE TAX_COLLECTOR_ITEM");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public TaxCollectorItem add(TaxCollectorItem entity) throws RepositoryException {
        utils.update(
            "INSERT INTO TAX_COLLECTOR_ITEM (TAX_COLLECTOR_ID, ITEM_ENTRY_ID, ITEM_TEMPLATE_ID, ITEM_EFFECTS, QUANTITY) VALUES (?, ?, ?, ?, ?)",
            stmt -> {
                stmt.setInt(1, entity.taxCollectorId());
                stmt.setInt(2, entity.entryId());
                stmt.setInt(3, entity.itemTemplateId());
                stmt.setString(4, effectsTransformer.serialize(entity.effects()));
                stmt.setInt(5, entity.quantity());
            }
        );

        return entity;
    }

    @Override
    public void update(TaxCollectorItem item) {
        final int count = utils.update(
            "UPDATE TAX_COLLECTOR_ITEM SET QUANTITY = ? WHERE TAX_COLLECTOR_ID = ? AND ITEM_ENTRY_ID = ?",
            stmt -> {
                stmt.setInt(1, item.quantity());
                stmt.setInt(2, item.taxCollectorId());
                stmt.setInt(3, item.entryId());
            }
        );

        if (count != 1) {
            throw new EntityNotFoundException();
        }
    }

    @Override
    public void delete(TaxCollectorItem entity) throws RepositoryException {
        final int count = utils.update(
            "DELETE FROM TAX_COLLECTOR_ITEM WHERE TAX_COLLECTOR_ID = ? AND ITEM_ENTRY_ID = ?",
            stmt -> {
                stmt.setInt(1, entity.taxCollectorId());
                stmt.setInt(2, entity.entryId());
            }
        );

        if (count != 1) {
            throw new EntityNotFoundException();
        }
    }

    @Override
    public void deleteByTaxCollector(TaxCollector taxCollector) {
        utils.update("DELETE FROM TAX_COLLECTOR_ITEM WHERE TAX_COLLECTOR_ID = ?", stmt -> stmt.setInt(1, taxCollector.id()));
    }

    @Override
    public TaxCollectorItem get(TaxCollectorItem entity) throws RepositoryException {
        return utils.findOne(
            "SELECT * FROM TAX_COLLECTOR_ITEM WHERE TAX_COLLECTOR_ID = ? AND ITEM_ENTRY_ID = ?",
            stmt -> {
                stmt.setInt(1, entity.taxCollectorId());
                stmt.setInt(2, entity.entryId());
            }
        );
    }

    @Override
    public boolean has(TaxCollectorItem entity) throws RepositoryException {
        return utils.aggregate(
            "SELECT COUNT(*) FROM TAX_COLLECTOR_ITEM WHERE TAX_COLLECTOR_ID = ? AND ITEM_ENTRY_ID = ?",
            stmt -> {
                stmt.setInt(1, entity.taxCollectorId());
                stmt.setInt(2, entity.entryId());
            }
        ) > 0;
    }

    @Override
    public Collection<TaxCollectorItem> byTaxCollector(TaxCollector taxCollector) {
        return utils.findAll(
            "SELECT * FROM TAX_COLLECTOR_ITEM WHERE TAX_COLLECTOR_ID = ?",
            stmt -> stmt.setInt(1, taxCollector.id())
        );
    }

    private class Loader implements RepositoryUtils.Loader<TaxCollectorItem> {
        @Override
        public TaxCollectorItem create(Record record) throws SQLException {
            return new TaxCollectorItem(
                record.getInt("TAX_COLLECTOR_ID"),
                record.getInt("ITEM_ENTRY_ID"),
                record.getInt("ITEM_TEMPLATE_ID"),
                record.unserialize("ITEM_EFFECTS", effectsTransformer),
                record.getNonNegativeInt("QUANTITY")
            );
        }

        @Override
        public TaxCollectorItem fillKeys(TaxCollectorItem entity, ResultSet keys) {
            throw new UnsupportedOperationException();
        }
    }
}
