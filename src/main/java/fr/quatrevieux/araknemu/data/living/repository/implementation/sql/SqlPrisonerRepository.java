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
import fr.quatrevieux.araknemu.data.living.entity.conquest.Prisoner;
import fr.quatrevieux.araknemu.data.living.repository.conquest.PrisonerRepository;
import fr.quatrevieux.araknemu.data.transformer.Transformer;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Collection;

/**
 * SQL implementation of the prisoner repository
 */
final class SqlPrisonerRepository implements PrisonerRepository {
    private final QueryExecutor executor;
    private final RepositoryUtils<Prisoner> utils;
    private final Transformer<Instant> instantTransformer;

    public SqlPrisonerRepository(QueryExecutor executor, Transformer<Instant> instantTransformer) {
        this.executor = executor;
        this.instantTransformer = instantTransformer;
        this.utils = new RepositoryUtils<>(this.executor, new Loader());
    }

    @Override
    public void initialize() throws RepositoryException {
        try {
            executor.query(
                "CREATE TABLE PRISONER (" +
                    "PLAYER_ID INTEGER PRIMARY KEY," +
                    "PRISON_ALIGNMENT INTEGER NOT NULL," +
                    "IMPRISONMENT_DATE TEXT NOT NULL" +
                ")"
            );
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public void destroy() throws RepositoryException {
        try {
            executor.query("DROP TABLE PRISONER");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public Prisoner add(Prisoner entity) throws RepositoryException {
        utils.update(
            "REPLACE INTO PRISONER (PLAYER_ID, PRISON_ALIGNMENT, IMPRISONMENT_DATE) VALUES (?, ?, ?)",
            stmt -> {
                stmt.setInt(1, entity.playerId());
                stmt.setInt(2, entity.prison().id());
                stmt.setString(3, instantTransformer.serialize(entity.imprisonmentDate()));
            }
        );

        return entity;
    }

    @Override
    public void delete(Prisoner entity) throws RepositoryException {
        if (utils.update("DELETE FROM PRISONER WHERE PLAYER_ID = ?", stmt -> stmt.setInt(1, entity.playerId())) < 1) {
            throw new EntityNotFoundException();
        }
    }

    @Override
    public Prisoner get(Prisoner entity) throws RepositoryException {
        return utils.findOne("SELECT * FROM PRISONER WHERE PLAYER_ID = ?", stmt -> stmt.setInt(1, entity.playerId()));
    }

    @Override
    public boolean has(Prisoner entity) throws RepositoryException {
        return utils.aggregate("SELECT COUNT(*) FROM PRISONER WHERE PLAYER_ID = ?", stmt -> stmt.setInt(1, entity.playerId())) > 0;
    }

    @Override
    public Collection<Prisoner> all() {
        return utils.findAll("SELECT * FROM PRISONER");
    }

    private class Loader implements RepositoryUtils.Loader<Prisoner> {
        @Override
        public Prisoner create(Record record) throws SQLException {
            return new Prisoner(
                record.getInt("PLAYER_ID"),
                Alignment.byId(record.getGTENegativeOneInt("PRISON_ALIGNMENT")),
                record.unserialize("IMPRISONMENT_DATE", instantTransformer)
            );
        }

        @Override
        public Prisoner fillKeys(Prisoner entity, ResultSet keys) {
            return entity;
        }
    }
}
