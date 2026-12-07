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
import fr.quatrevieux.araknemu.data.living.entity.mount.Mount;
import fr.quatrevieux.araknemu.data.living.entity.mount.MountItem;
import fr.quatrevieux.araknemu.data.living.repository.mount.MountItemRepository;
import fr.quatrevieux.araknemu.data.transformer.Transformer;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;
import java.util.List;

/**
 * SQL implementation for items stored into the inventory of the mounts
 */
final class SqlMountItemRepository implements MountItemRepository {
    private final QueryExecutor executor;
    private final RepositoryUtils<MountItem> utils;
    private final Transformer<List<ItemTemplateEffectEntry>> effectsTransformer;

    public SqlMountItemRepository(QueryExecutor executor, Transformer<List<ItemTemplateEffectEntry>> effectsTransformer) {
        this.executor = executor;
        this.effectsTransformer = effectsTransformer;
        this.utils = new RepositoryUtils<>(this.executor, new Loader());
    }

    @Override
    public void initialize() throws RepositoryException {
        try {
            executor.query(
                "CREATE TABLE MOUNT_ITEM (" +
                    "MOUNT_ID INTEGER," +
                    "SERVER_ID INTEGER," +
                    "ITEM_ENTRY_ID INTEGER," +
                    "ITEM_TEMPLATE_ID INTEGER," +
                    "ITEM_EFFECTS TEXT," +
                    "QUANTITY INTEGER," +
                    "PRIMARY KEY (MOUNT_ID, SERVER_ID, ITEM_ENTRY_ID)" +
                ")"
            );
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public void destroy() throws RepositoryException {
        try {
            executor.query("DROP TABLE MOUNT_ITEM");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public void update(MountItem item) {
        final int count = utils.update(
            "UPDATE MOUNT_ITEM SET QUANTITY = ? WHERE MOUNT_ID = ? AND SERVER_ID = ? AND ITEM_ENTRY_ID = ?",
            stmt -> {
                stmt.setInt(1, item.quantity());
                stmt.setInt(2, item.mountId());
                stmt.setInt(3, item.serverId());
                stmt.setInt(4, item.entryId());
            }
        );

        if (count != 1) {
            throw new EntityNotFoundException();
        }
    }

    @Override
    public void delete(MountItem item) {
        final int count = utils.update(
            "DELETE FROM MOUNT_ITEM WHERE MOUNT_ID = ? AND SERVER_ID = ? AND ITEM_ENTRY_ID = ?",
            stmt -> {
                stmt.setInt(1, item.mountId());
                stmt.setInt(2, item.serverId());
                stmt.setInt(3, item.entryId());
            }
        );

        if (count != 1) {
            throw new EntityNotFoundException();
        }
    }

    @Override
    public MountItem add(MountItem entity) throws RepositoryException {
        utils.update(
            "INSERT INTO MOUNT_ITEM (MOUNT_ID, SERVER_ID, ITEM_ENTRY_ID, ITEM_TEMPLATE_ID, ITEM_EFFECTS, QUANTITY) VALUES (?, ?, ?, ?, ?, ?)",
            stmt -> {
                stmt.setInt(1, entity.mountId());
                stmt.setInt(2, entity.serverId());
                stmt.setInt(3, entity.entryId());
                stmt.setInt(4, entity.itemTemplateId());
                stmt.setString(5, effectsTransformer.serialize(entity.effects()));
                stmt.setInt(6, entity.quantity());
            }
        );

        return entity;
    }

    @Override
    public MountItem get(MountItem entity) throws RepositoryException {
        return utils.findOne(
            "SELECT * FROM MOUNT_ITEM WHERE MOUNT_ID = ? AND SERVER_ID = ? AND ITEM_ENTRY_ID = ?",
            stmt -> {
                stmt.setInt(1, entity.mountId());
                stmt.setInt(2, entity.serverId());
                stmt.setInt(3, entity.entryId());
            }
        );
    }

    @Override
    public boolean has(MountItem entity) throws RepositoryException {
        return utils.aggregate(
            "SELECT COUNT(*) FROM MOUNT_ITEM WHERE MOUNT_ID = ? AND SERVER_ID = ? AND ITEM_ENTRY_ID = ?",
            stmt -> {
                stmt.setInt(1, entity.mountId());
                stmt.setInt(2, entity.serverId());
                stmt.setInt(3, entity.entryId());
            }
        ) > 0;
    }

    @Override
    public Collection<MountItem> byMount(Mount mount) {
        return utils.findAll(
            "SELECT * FROM MOUNT_ITEM WHERE MOUNT_ID = ? AND SERVER_ID = ?",
            stmt -> {
                stmt.setInt(1, mount.id());
                stmt.setInt(2, mount.serverId());
            }
        );
    }

    private class Loader implements RepositoryUtils.Loader<MountItem> {
        @Override
        public MountItem create(Record record) throws SQLException {
            return new MountItem(
                record.getInt("MOUNT_ID"),
                record.getInt("SERVER_ID"),
                record.getInt("ITEM_ENTRY_ID"),
                record.getInt("ITEM_TEMPLATE_ID"),
                record.unserialize("ITEM_EFFECTS", effectsTransformer),
                record.getNonNegativeInt("QUANTITY")
            );
        }

        @Override
        public MountItem fillKeys(MountItem entity, ResultSet keys) {
            throw new UnsupportedOperationException();
        }
    }
}
