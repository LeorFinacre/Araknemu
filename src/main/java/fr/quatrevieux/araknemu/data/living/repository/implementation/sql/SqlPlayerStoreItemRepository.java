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
import fr.quatrevieux.araknemu.data.living.entity.player.PlayerStoreItem;
import fr.quatrevieux.araknemu.data.living.repository.player.PlayerStoreItemRepository;
import fr.quatrevieux.araknemu.data.transformer.Transformer;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;
import java.util.List;

/**
 * SQL implementation of the player store item repository
 */
final class SqlPlayerStoreItemRepository implements PlayerStoreItemRepository {
    private final QueryExecutor executor;
    private final RepositoryUtils<PlayerStoreItem> utils;
    private final Transformer<List<ItemTemplateEffectEntry>> effectsTransformer;

    public SqlPlayerStoreItemRepository(QueryExecutor executor, Transformer<List<ItemTemplateEffectEntry>> effectsTransformer) {
        this.executor = executor;
        this.effectsTransformer = effectsTransformer;
        this.utils = new RepositoryUtils<>(this.executor, new Loader());
    }

    @Override
    public void initialize() throws RepositoryException {
        try {
            executor.query(
                "CREATE TABLE PLAYER_STORE_ITEM (" +
                    "PLAYER_ID INTEGER," +
                    "ITEM_ENTRY_ID INTEGER," +
                    "ITEM_TEMPLATE_ID INTEGER," +
                    "ITEM_EFFECTS TEXT," +
                    "QUANTITY SMALLINT," +
                    "PRICE BIGINT," +
                    "PRIMARY KEY (PLAYER_ID, ITEM_ENTRY_ID)" +
                ")"
            );
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public void destroy() throws RepositoryException {
        try {
            executor.query("DROP TABLE PLAYER_STORE_ITEM");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public PlayerStoreItem add(PlayerStoreItem entity) throws RepositoryException {
        utils.update(
            "INSERT INTO PLAYER_STORE_ITEM (PLAYER_ID, ITEM_ENTRY_ID, ITEM_TEMPLATE_ID, ITEM_EFFECTS, QUANTITY, PRICE) VALUES (?, ?, ?, ?, ?, ?)",
            stmt -> {
                stmt.setInt(1,    entity.playerId());
                stmt.setInt(2,    entity.entryId());
                stmt.setInt(3,    entity.itemTemplateId());
                stmt.setString(4, effectsTransformer.serialize(entity.effects()));
                stmt.setInt(5,    entity.quantity());
                stmt.setLong(6,   entity.price());
            }
        );

        return entity;
    }

    @Override
    public void update(PlayerStoreItem item) {
        final int count = utils.update(
            "UPDATE PLAYER_STORE_ITEM SET QUANTITY = ?, PRICE = ? WHERE PLAYER_ID = ? AND ITEM_ENTRY_ID = ?",
            stmt -> {
                stmt.setInt(1,  item.quantity());
                stmt.setLong(2, item.price());
                stmt.setInt(3,  item.playerId());
                stmt.setInt(4,  item.entryId());
            }
        );

        if (count != 1) {
            throw new EntityNotFoundException();
        }
    }

    @Override
    public void delete(PlayerStoreItem item) {
        final int count = utils.update(
            "DELETE FROM PLAYER_STORE_ITEM WHERE PLAYER_ID = ? AND ITEM_ENTRY_ID = ?",
            stmt -> {
                stmt.setInt(1, item.playerId());
                stmt.setInt(2, item.entryId());
            }
        );

        if (count != 1) {
            throw new EntityNotFoundException();
        }
    }

    @Override
    public PlayerStoreItem get(PlayerStoreItem entity) throws RepositoryException {
        return utils.findOne(
            "SELECT * FROM PLAYER_STORE_ITEM WHERE PLAYER_ID = ? AND ITEM_ENTRY_ID = ?",
            stmt -> {
                stmt.setInt(1, entity.playerId());
                stmt.setInt(2, entity.entryId());
            }
        );
    }

    @Override
    public boolean has(PlayerStoreItem entity) throws RepositoryException {
        return utils.aggregate(
            "SELECT COUNT(*) FROM PLAYER_STORE_ITEM WHERE PLAYER_ID = ? AND ITEM_ENTRY_ID = ?",
            stmt -> {
                stmt.setInt(1, entity.playerId());
                stmt.setInt(2, entity.entryId());
            }
        ) > 0;
    }

    @Override
    public Collection<PlayerStoreItem> byPlayer(int playerId) {
        return utils.findAll(
            "SELECT * FROM PLAYER_STORE_ITEM WHERE PLAYER_ID = ? ORDER BY ITEM_ENTRY_ID",
            stmt -> stmt.setInt(1, playerId)
        );
    }

    private class Loader implements RepositoryUtils.Loader<PlayerStoreItem> {
        @Override
        public PlayerStoreItem create(Record record) throws SQLException {
            return new PlayerStoreItem(
                record.getInt("PLAYER_ID"),
                record.getInt("ITEM_ENTRY_ID"),
                record.getInt("ITEM_TEMPLATE_ID"),
                record.unserialize("ITEM_EFFECTS", effectsTransformer),
                record.getNonNegativeInt("QUANTITY"),
                record.getNonNegativeLong("PRICE")
            );
        }

        @Override
        public PlayerStoreItem fillKeys(PlayerStoreItem entity, ResultSet keys) {
            throw new UnsupportedOperationException();
        }
    }
}
