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
import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.living.entity.conquest.ConquestVillageOwner;
import fr.quatrevieux.araknemu.data.living.repository.conquest.ConquestVillageOwnerRepository;
import fr.quatrevieux.araknemu.data.transformer.Transformer;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Collection;

/**
 * SQL implementation of the conquest village owner repository
 */
final class SqlConquestVillageOwnerRepository implements ConquestVillageOwnerRepository {
    private final QueryExecutor executor;
    private final RepositoryUtils<ConquestVillageOwner> utils;
    private final Transformer<Instant> instantTransformer;

    public SqlConquestVillageOwnerRepository(QueryExecutor executor, Transformer<Instant> instantTransformer) {
        this.executor = executor;
        this.instantTransformer = instantTransformer;
        this.utils = new RepositoryUtils<>(this.executor, new Loader());
    }

    @Override
    public void initialize() throws RepositoryException {
        try {
            executor.query(
                "CREATE TABLE CONQUEST_VILLAGE_OWNER (" +
                    "SERVER_ID INTEGER NOT NULL," +
                    "VILLAGE_ID INTEGER NOT NULL," +
                    "ALIGNMENT INTEGER NOT NULL," +
                    "CAPTURE_DATE TEXT NOT NULL," +
                    "PRIMARY KEY (SERVER_ID, VILLAGE_ID)" +
                ")"
            );
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public void destroy() throws RepositoryException {
        try {
            executor.query("DROP TABLE CONQUEST_VILLAGE_OWNER");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public ConquestVillageOwner add(ConquestVillageOwner entity) throws RepositoryException {
        utils.update(
            "INSERT INTO CONQUEST_VILLAGE_OWNER (SERVER_ID, VILLAGE_ID, ALIGNMENT, CAPTURE_DATE) VALUES (?, ?, ?, ?)",
            stmt -> {
                stmt.setInt(1, entity.serverId());
                stmt.setInt(2, entity.villageId());
                stmt.setInt(3, entity.alignment().id());
                stmt.setString(4, instantTransformer.serialize(entity.captureDate()));
            }
        );

        return entity;
    }

    @Override
    public void delete(ConquestVillageOwner entity) throws RepositoryException {
        if (utils.update("DELETE FROM CONQUEST_VILLAGE_OWNER WHERE SERVER_ID = ? AND VILLAGE_ID = ?", stmt -> {
            stmt.setInt(1, entity.serverId());
            stmt.setInt(2, entity.villageId());
        }) < 1) {
            throw new EntityNotFoundException();
        }
    }

    @Override
    public ConquestVillageOwner get(ConquestVillageOwner entity) throws RepositoryException {
        return utils.findOne(
            "SELECT * FROM CONQUEST_VILLAGE_OWNER WHERE SERVER_ID = ? AND VILLAGE_ID = ?",
            stmt -> {
                stmt.setInt(1, entity.serverId());
                stmt.setInt(2, entity.villageId());
            }
        );
    }

    @Override
    public boolean has(ConquestVillageOwner entity) throws RepositoryException {
        return utils.aggregate(
            "SELECT COUNT(*) FROM CONQUEST_VILLAGE_OWNER WHERE SERVER_ID = ? AND VILLAGE_ID = ?",
            stmt -> {
                stmt.setInt(1, entity.serverId());
                stmt.setInt(2, entity.villageId());
            }
        ) > 0;
    }

    @Override
    public Collection<ConquestVillageOwner> byServer(int serverId) {
        return utils.findAll(
            "SELECT * FROM CONQUEST_VILLAGE_OWNER WHERE SERVER_ID = ?",
            stmt -> stmt.setInt(1, serverId)
        );
    }

    @Override
    public void save(ConquestVillageOwner owner) {
        if (utils.update(
            "UPDATE CONQUEST_VILLAGE_OWNER SET ALIGNMENT = ?, CAPTURE_DATE = ? WHERE SERVER_ID = ? AND VILLAGE_ID = ?",
            stmt -> {
                stmt.setInt(1, owner.alignment().id());
                stmt.setString(2, instantTransformer.serialize(owner.captureDate()));
                stmt.setInt(3, owner.serverId());
                stmt.setInt(4, owner.villageId());
            }
        ) < 1) {
            throw new EntityNotFoundException();
        }
    }

    private class Loader implements RepositoryUtils.Loader<ConquestVillageOwner> {
        @Override
        public ConquestVillageOwner create(Record record) throws SQLException {
            return new ConquestVillageOwner(
                record.getInt("SERVER_ID"),
                record.getInt("VILLAGE_ID"),
                Alignment.byId(record.getGTENegativeOneInt("ALIGNMENT")),
                record.unserialize("CAPTURE_DATE", instantTransformer)
            );
        }

        @Override
        public ConquestVillageOwner fillKeys(ConquestVillageOwner entity, ResultSet keys) {
            return entity;
        }
    }
}
