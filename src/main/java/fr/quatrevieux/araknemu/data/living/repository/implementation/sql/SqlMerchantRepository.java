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

import fr.arakne.utils.maps.constant.Direction;
import fr.arakne.utils.value.Colors;
import fr.quatrevieux.araknemu.core.dbal.executor.QueryExecutor;
import fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException;
import fr.quatrevieux.araknemu.core.dbal.repository.Record;
import fr.quatrevieux.araknemu.core.dbal.repository.RepositoryException;
import fr.quatrevieux.araknemu.core.dbal.repository.RepositoryUtils;
import fr.quatrevieux.araknemu.data.living.entity.player.Merchant;
import fr.quatrevieux.araknemu.data.living.repository.player.MerchantRepository;
import fr.quatrevieux.araknemu.data.value.Position;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;

/**
 * SQL implementation of the merchant repository
 */
final class SqlMerchantRepository implements MerchantRepository {
    private final QueryExecutor executor;
    private final RepositoryUtils<Merchant> utils;

    public SqlMerchantRepository(QueryExecutor executor) {
        this.executor = executor;
        this.utils = new RepositoryUtils<>(this.executor, new Loader());
    }

    @Override
    public void initialize() throws RepositoryException {
        try {
            executor.query(
                "CREATE TABLE MERCHANT (" +
                    "PLAYER_ID INTEGER PRIMARY KEY," +
                    "SERVER_ID INTEGER," +
                    "MAP_ID INTEGER," +
                    "CELL_ID INTEGER," +
                    "ORIENTATION INTEGER," +
                    "PLAYER_NAME VARCHAR(32)," +
                    "GFX_ID INTEGER," +
                    "GFX_SIZE VARCHAR(16)," +
                    "COLOR1 INTEGER," +
                    "COLOR2 INTEGER," +
                    "COLOR3 INTEGER," +
                    "ACCESSORIES VARCHAR(64)," +
                    "GUILD_NAME VARCHAR(32)," +
                    "GUILD_EMBLEM VARCHAR(32)," +
                    "EARNED_KAMAS BIGINT" +
                ")"
            );
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public void destroy() throws RepositoryException {
        try {
            executor.query("DROP TABLE MERCHANT");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public Merchant add(Merchant entity) throws RepositoryException {
        utils.update(
            "INSERT INTO MERCHANT " +
                "(PLAYER_ID, SERVER_ID, MAP_ID, CELL_ID, ORIENTATION, PLAYER_NAME, GFX_ID, GFX_SIZE, COLOR1, COLOR2, COLOR3, ACCESSORIES, GUILD_NAME, GUILD_EMBLEM, EARNED_KAMAS) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
            stmt -> {
                stmt.setInt(1,     entity.playerId());
                stmt.setInt(2,     entity.serverId());
                stmt.setInt(3,     entity.position().map());
                stmt.setInt(4,     entity.position().cell());
                stmt.setInt(5,     entity.orientation().ordinal());
                stmt.setString(6,  entity.name());
                stmt.setInt(7,     entity.gfxId());
                stmt.setString(8,  entity.size());
                stmt.setInt(9,     entity.colors().color1());
                stmt.setInt(10,    entity.colors().color2());
                stmt.setInt(11,    entity.colors().color3());
                stmt.setString(12, entity.accessories());
                stmt.setString(13, entity.guildName());
                stmt.setString(14, entity.guildEmblem());
                stmt.setLong(15,   entity.earnedKamas());
            }
        );

        return entity;
    }

    @Override
    public void update(Merchant merchant) {
        final int count = utils.update(
            "UPDATE MERCHANT SET EARNED_KAMAS = ? WHERE PLAYER_ID = ?",
            stmt -> {
                stmt.setLong(1, merchant.earnedKamas());
                stmt.setInt(2,  merchant.playerId());
            }
        );

        if (count != 1) {
            throw new EntityNotFoundException();
        }
    }

    @Override
    public void delete(Merchant merchant) {
        utils.update(
            "DELETE FROM MERCHANT WHERE PLAYER_ID = ?",
            stmt -> stmt.setInt(1, merchant.playerId())
        );
    }

    @Override
    public Merchant get(Merchant entity) throws RepositoryException {
        return utils.findOne(
            "SELECT * FROM MERCHANT WHERE PLAYER_ID = ?",
            stmt -> stmt.setInt(1, entity.playerId())
        );
    }

    @Override
    public boolean has(Merchant entity) throws RepositoryException {
        return utils.aggregate(
            "SELECT COUNT(*) FROM MERCHANT WHERE PLAYER_ID = ?",
            stmt -> stmt.setInt(1, entity.playerId())
        ) > 0;
    }

    @Override
    public Collection<Merchant> byMap(int serverId, int mapId) {
        return utils.findAll(
            "SELECT * FROM MERCHANT WHERE SERVER_ID = ? AND MAP_ID = ?",
            stmt -> {
                stmt.setInt(1, serverId);
                stmt.setInt(2, mapId);
            }
        );
    }

    private static class Loader implements RepositoryUtils.Loader<Merchant> {
        private final Direction[] directions = Direction.values();

        @Override
        public Merchant create(Record record) throws SQLException {
            return new Merchant(
                record.getInt("PLAYER_ID"),
                record.getInt("SERVER_ID"),
                new Position(record.getNonNegativeInt("MAP_ID"), record.getNonNegativeInt("CELL_ID")),
                record.getArrayValue("ORIENTATION", directions),
                record.getString("PLAYER_NAME"),
                record.getInt("GFX_ID"),
                record.getString("GFX_SIZE"),
                createColors(record),
                record.getString("ACCESSORIES"),
                record.getString("GUILD_NAME"),
                record.getString("GUILD_EMBLEM"),
                record.getNonNegativeLong("EARNED_KAMAS")
            );
        }

        @Override
        public Merchant fillKeys(Merchant entity, ResultSet keys) {
            throw new UnsupportedOperationException();
        }

        @SuppressWarnings("argument") // Ignore invalid colors error
        private Colors createColors(Record record) throws SQLException {
            return new Colors(
                record.getInt("COLOR1"),
                record.getInt("COLOR2"),
                record.getInt("COLOR3")
            );
        }
    }
}
