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
import fr.quatrevieux.araknemu.data.living.repository.mount.MountRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;

/**
 * SQL implementation of the mount repository
 */
final class SqlMountRepository implements MountRepository {
    private final QueryExecutor executor;
    private final RepositoryUtils<Mount> utils;

    public SqlMountRepository(QueryExecutor executor) {
        this.executor = executor;
        this.utils = new RepositoryUtils<>(this.executor, new Loader());
    }

    @Override
    public void initialize() throws RepositoryException {
        try {
            executor.query(
                "CREATE TABLE MOUNT (" +
                    "MOUNT_ID INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "SERVER_ID INTEGER NOT NULL," +
                    "OWNER_ID INTEGER NOT NULL," +
                    "MODEL_ID INTEGER," +
                    "NAME VARCHAR(32)," +
                    "GENDER INTEGER," +
                    "LEVEL INTEGER," +
                    "EXPERIENCE BIGINT," +
                    "CAPACITIES VARCHAR(32)," +
                    "WILD BOOLEAN," +
                    "CASTRATED BOOLEAN," +
                    "LOCATION INTEGER," +
                    "RIDING BOOLEAN," +
                    "XP_PERCENT INTEGER," +
                    "ENERGY INTEGER," +
                    "MATURITY INTEGER," +
                    "SERENITY INTEGER," +
                    "LOVE INTEGER," +
                    "STAMINA INTEGER," +
                    "TIREDNESS INTEGER," +
                    "REPRODUCTIONS INTEGER," +
                    "ANCESTORS VARCHAR(255)," +
                    "PARK_MAP_ID INTEGER NOT NULL DEFAULT 0," +
                    "PARK_CELL INTEGER NOT NULL DEFAULT -1," +
                    "FECUNDATION_DATE BIGINT NOT NULL DEFAULT 0," +
                    "COUPLE_ID INTEGER NOT NULL DEFAULT 0," +
                    "UNIQUE (MOUNT_ID, SERVER_ID)" +
                ")"
            );
            executor.query("CREATE INDEX IDX_MOUNT_OWNER ON MOUNT (SERVER_ID, OWNER_ID)");
            executor.query("CREATE INDEX IDX_MOUNT_LOCATION ON MOUNT (SERVER_ID, LOCATION)");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public void destroy() throws RepositoryException {
        try {
            executor.query("DROP TABLE MOUNT");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public Mount add(Mount entity) throws RepositoryException {
        return utils.update(
            "INSERT INTO MOUNT (SERVER_ID, OWNER_ID, MODEL_ID, NAME, GENDER, LEVEL, EXPERIENCE, CAPACITIES, WILD, CASTRATED, LOCATION, RIDING, XP_PERCENT, ENERGY, MATURITY, SERENITY, LOVE, STAMINA, TIREDNESS, REPRODUCTIONS, ANCESTORS, PARK_MAP_ID, PARK_CELL, FECUNDATION_DATE, COUPLE_ID) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
            stmt -> {
                stmt.setInt(1, entity.serverId());
                stmt.setInt(2, entity.ownerId());
                stmt.setInt(3, entity.modelId());
                stmt.setString(4, entity.name());
                stmt.setInt(5, entity.gender());
                stmt.setInt(6, entity.level());
                stmt.setLong(7, entity.experience());
                stmt.setString(8, entity.capacities());
                stmt.setBoolean(9, entity.wild());
                stmt.setBoolean(10, entity.castrated());
                stmt.setInt(11, entity.location());
                stmt.setBoolean(12, entity.riding());
                stmt.setInt(13, entity.xpPercent());
                stmt.setInt(14, entity.energy());
                stmt.setInt(15, entity.maturity());
                stmt.setInt(16, entity.serenity());
                stmt.setInt(17, entity.love());
                stmt.setInt(18, entity.stamina());
                stmt.setInt(19, entity.tiredness());
                stmt.setInt(20, entity.reproductions());
                stmt.setString(21, entity.ancestors());
                stmt.setInt(22, entity.parkMapId());
                stmt.setInt(23, entity.parkCell());
                stmt.setLong(24, entity.fecundationDate());
                stmt.setInt(25, entity.coupleId());
            },
            entity
        );
    }

    @Override
    public void save(Mount entity) {
        utils.update(
            "UPDATE MOUNT SET OWNER_ID = ?, MODEL_ID = ?, NAME = ?, GENDER = ?, LEVEL = ?, EXPERIENCE = ?, CAPACITIES = ?, WILD = ?, CASTRATED = ?, LOCATION = ?, RIDING = ?, XP_PERCENT = ?, ENERGY = ?, MATURITY = ?, SERENITY = ?, LOVE = ?, STAMINA = ?, TIREDNESS = ?, REPRODUCTIONS = ?, ANCESTORS = ?, PARK_MAP_ID = ?, PARK_CELL = ?, FECUNDATION_DATE = ?, COUPLE_ID = ? WHERE MOUNT_ID = ? AND SERVER_ID = ?",
            stmt -> {
                stmt.setInt(1, entity.ownerId());
                stmt.setInt(2, entity.modelId());
                stmt.setString(3, entity.name());
                stmt.setInt(4, entity.gender());
                stmt.setInt(5, entity.level());
                stmt.setLong(6, entity.experience());
                stmt.setString(7, entity.capacities());
                stmt.setBoolean(8, entity.wild());
                stmt.setBoolean(9, entity.castrated());
                stmt.setInt(10, entity.location());
                stmt.setBoolean(11, entity.riding());
                stmt.setInt(12, entity.xpPercent());
                stmt.setInt(13, entity.energy());
                stmt.setInt(14, entity.maturity());
                stmt.setInt(15, entity.serenity());
                stmt.setInt(16, entity.love());
                stmt.setInt(17, entity.stamina());
                stmt.setInt(18, entity.tiredness());
                stmt.setInt(19, entity.reproductions());
                stmt.setString(20, entity.ancestors());
                stmt.setInt(21, entity.parkMapId());
                stmt.setInt(22, entity.parkCell());
                stmt.setLong(23, entity.fecundationDate());
                stmt.setInt(24, entity.coupleId());
                stmt.setInt(25, entity.id());
                stmt.setInt(26, entity.serverId());
            }
        );
    }

    @Override
    public void delete(Mount entity) throws RepositoryException {
        if (utils.update("DELETE FROM MOUNT WHERE MOUNT_ID = ? AND SERVER_ID = ?", stmt -> {
            stmt.setInt(1, entity.id());
            stmt.setInt(2, entity.serverId());
        }) < 1) {
            throw new EntityNotFoundException();
        }
    }

    @Override
    public Mount get(Mount entity) throws RepositoryException {
        return utils.findOne(
            "SELECT * FROM MOUNT WHERE MOUNT_ID = ? AND SERVER_ID = ?",
            stmt -> {
                stmt.setInt(1, entity.id());
                stmt.setInt(2, entity.serverId());
            }
        );
    }

    @Override
    public boolean has(Mount entity) throws RepositoryException {
        return utils.aggregate(
            "SELECT COUNT(*) FROM MOUNT WHERE MOUNT_ID = ? AND SERVER_ID = ?",
            stmt -> {
                stmt.setInt(1, entity.id());
                stmt.setInt(2, entity.serverId());
            }
        ) > 0;
    }

    @Override
    public Collection<Mount> byLocation(int serverId, int location) {
        return utils.findAll(
            "SELECT * FROM MOUNT WHERE SERVER_ID = ? AND LOCATION = ?",
            stmt -> {
                stmt.setInt(1, serverId);
                stmt.setInt(2, location);
            }
        );
    }

    @Override
    public Collection<Mount> byOwner(int serverId, int ownerId) {
        return utils.findAll(
            "SELECT * FROM MOUNT WHERE SERVER_ID = ? AND OWNER_ID = ?",
            stmt -> {
                stmt.setInt(1, serverId);
                stmt.setInt(2, ownerId);
            }
        );
    }

    private static class Loader implements RepositoryUtils.Loader<Mount> {
        @Override
        public Mount create(Record record) throws SQLException {
            final Mount mount = new Mount(
                record.getInt("MOUNT_ID"),
                record.getInt("SERVER_ID"),
                record.getInt("OWNER_ID"),
                record.getNonNegativeInt("MODEL_ID"),
                record.getString("NAME"),
                record.getNonNegativeInt("GENDER"),
                record.getPositiveInt("LEVEL"),
                record.getNonNegativeLong("EXPERIENCE"),
                record.getString("CAPACITIES"),
                record.getBoolean("WILD"),
                record.getBoolean("CASTRATED"),
                record.getNonNegativeInt("LOCATION"),
                record.getBoolean("RIDING"),
                record.getNonNegativeInt("XP_PERCENT"),
                record.getNonNegativeInt("ENERGY"),
                record.getNonNegativeInt("MATURITY"),
                record.getInt("SERENITY"),
                record.getNonNegativeInt("LOVE"),
                record.getNonNegativeInt("STAMINA"),
                record.getNonNegativeInt("TIREDNESS"),
                record.getNonNegativeInt("REPRODUCTIONS"),
                record.getString("ANCESTORS")
            );

            mount.setParkMapId(record.getNonNegativeInt("PARK_MAP_ID"));
            mount.setParkCell(record.getInt("PARK_CELL"));
            mount.setFecundationDate(record.getNonNegativeLong("FECUNDATION_DATE"));
            mount.setCoupleId(record.getInt("COUPLE_ID"));

            return mount;
        }

        @Override
        public Mount fillKeys(Mount entity, ResultSet keys) throws SQLException {
            return entity.withId(keys.getInt(1));
        }
    }
}
