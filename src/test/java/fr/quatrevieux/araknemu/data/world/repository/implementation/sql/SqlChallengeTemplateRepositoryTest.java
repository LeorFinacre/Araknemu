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

import fr.quatrevieux.araknemu.core.dbal.executor.ConnectionPoolExecutor;
import fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException;
import fr.quatrevieux.araknemu.data.world.entity.fight.ChallengeTemplate;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqlChallengeTemplateRepositoryTest extends GameBaseCase {
    private SqlChallengeTemplateRepository repository;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        repository = new SqlChallengeTemplateRepository(
            new ConnectionPoolExecutor(app.database().get("game"))
        );

        dataSet.pushChallenge(new ChallengeTemplate(3, "Désigné volontaire", 20, 25, 4, ChallengeTemplate.SEVERAL_ENEMIES));
        dataSet.pushChallenge(new ChallengeTemplate(17, "Intouchable", 40, 40, 5, 0));
    }

    @Test
    void getNotFound() {
        assertThrows(EntityNotFoundException.class, () -> repository.get(new ChallengeTemplate(404, "", 0, 0, 0, 0)));
    }

    @Test
    void getFound() {
        ChallengeTemplate template = repository.get(new ChallengeTemplate(3, "", 0, 0, 0, 0));

        assertEquals(3, template.id());
        assertEquals("Désigné volontaire", template.name());
        assertEquals(20, template.experienceBonus());
        assertEquals(25, template.dropBonus());
        assertEquals(4, template.bonusPerMonster());
        assertEquals(1, template.conditions());
        assertTrue(template.needs(ChallengeTemplate.SEVERAL_ENEMIES));
        assertFalse(template.needs(ChallengeTemplate.SEVERAL_ALLIES));
    }

    @Test
    void has() {
        assertTrue(repository.has(new ChallengeTemplate(17, "", 0, 0, 0, 0)));
        assertFalse(repository.has(new ChallengeTemplate(404, "", 0, 0, 0, 0)));
    }

    @Test
    void all() {
        assertEquals(2, repository.all().size());
    }
}
