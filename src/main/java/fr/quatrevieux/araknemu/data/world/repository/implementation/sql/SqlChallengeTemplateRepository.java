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
import fr.quatrevieux.araknemu.data.world.entity.fight.ChallengeTemplate;
import fr.quatrevieux.araknemu.data.world.repository.fight.ChallengeTemplateRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;

/**
 * SQL implementation for fight challenges templates
 */
final class SqlChallengeTemplateRepository implements ChallengeTemplateRepository {
    private final QueryExecutor executor;
    private final RepositoryUtils<ChallengeTemplate> utils;

    public SqlChallengeTemplateRepository(QueryExecutor executor) {
        this.executor = executor;
        this.utils = new RepositoryUtils<>(this.executor, new Loader());
    }

    @Override
    public void initialize() throws RepositoryException {
        try {
            executor.query(
                "CREATE TABLE FIGHT_CHALLENGE (" +
                    "CHALLENGE_ID INTEGER PRIMARY KEY," +
                    "CHALLENGE_NAME VARCHAR(50)," +
                    "XP_BONUS INTEGER," +
                    "DROP_BONUS INTEGER," +
                    "BONUS_PER_MONSTER INTEGER," +
                    "CONDITIONS INTEGER" +
                ")"
            );
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public void destroy() throws RepositoryException {
        try {
            executor.query("DROP TABLE FIGHT_CHALLENGE");
        } catch (SQLException e) {
            throw new RepositoryException(e);
        }
    }

    @Override
    public ChallengeTemplate get(ChallengeTemplate entity) throws RepositoryException {
        return utils.findOne(
            "SELECT * FROM FIGHT_CHALLENGE WHERE CHALLENGE_ID = ?",
            stmt -> stmt.setInt(1, entity.id())
        );
    }

    @Override
    public boolean has(ChallengeTemplate entity) throws RepositoryException {
        return utils.aggregate(
            "SELECT COUNT(*) FROM FIGHT_CHALLENGE WHERE CHALLENGE_ID = ?",
            stmt -> stmt.setInt(1, entity.id())
        ) > 0;
    }

    @Override
    public Collection<ChallengeTemplate> all() {
        return utils.findAll("SELECT * FROM FIGHT_CHALLENGE");
    }

    private static class Loader implements RepositoryUtils.Loader<ChallengeTemplate> {
        @Override
        public ChallengeTemplate create(Record record) throws SQLException {
            return new ChallengeTemplate(
                record.getNonNegativeInt("CHALLENGE_ID"),
                record.getString("CHALLENGE_NAME"),
                record.getNonNegativeInt("XP_BONUS"),
                record.getNonNegativeInt("DROP_BONUS"),
                record.getNonNegativeInt("BONUS_PER_MONSTER"),
                record.getInt("CONDITIONS")
            );
        }

        @Override
        public ChallengeTemplate fillKeys(ChallengeTemplate entity, ResultSet keys) {
            throw new RepositoryException("Read-only entity");
        }
    }
}
