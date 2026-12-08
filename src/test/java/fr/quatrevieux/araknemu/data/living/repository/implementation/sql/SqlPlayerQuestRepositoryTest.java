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

import fr.quatrevieux.araknemu.core.dbal.executor.ConnectionPoolExecutor;
import fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException;
import fr.quatrevieux.araknemu.data.living.entity.player.PlayerQuest;
import fr.quatrevieux.araknemu.data.living.transformer.InstantTransformer;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqlPlayerQuestRepositoryTest extends GameBaseCase {
    private SqlPlayerQuestRepository repository;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.use(PlayerQuest.class);

        repository = new SqlPlayerQuestRepository(
            new ConnectionPoolExecutor(app.database().get("game")),
            new InstantTransformer()
        );
    }

    @Test
    void getNotFound() {
        assertThrows(EntityNotFoundException.class, () -> repository.get(new PlayerQuest(1, 3, 10)));
    }

    @Test
    void addAndGet() {
        repository.add(new PlayerQuest(1, 3, 10, false, new int[] {100, 101}));

        PlayerQuest quest = repository.get(new PlayerQuest(1, 3, 0));

        assertEquals(1, quest.playerId());
        assertEquals(3, quest.questId());
        assertEquals(10, quest.stepId());
        assertFalse(quest.finished());
        assertArrayEquals(new int[] {100, 101}, quest.validatedObjectives());
        assertNull(quest.finishedAt());
    }

    @Test
    void addAndGetWithFinishDate() {
        Instant finishedAt = Instant.parse("2026-12-06T10:15:30Z");
        repository.add(new PlayerQuest(1, 3, 10, true, new int[0], finishedAt));

        PlayerQuest quest = repository.get(new PlayerQuest(1, 3, 0));

        assertTrue(quest.finished());
        assertEquals(finishedAt, quest.finishedAt());
    }

    @Test
    void addShouldReplace() {
        PlayerQuest quest = repository.add(new PlayerQuest(1, 3, 10));

        quest.setStepId(11);
        quest.setFinished(true);
        repository.add(quest);

        PlayerQuest saved = repository.get(new PlayerQuest(1, 3, 0));

        assertEquals(11, saved.stepId());
        assertTrue(saved.finished());
        assertArrayEquals(new int[0], saved.validatedObjectives());
    }

    @Test
    void hasAndDelete() {
        PlayerQuest quest = repository.add(new PlayerQuest(1, 3, 10));

        assertTrue(repository.has(new PlayerQuest(1, 3, 0)));
        assertFalse(repository.has(new PlayerQuest(2, 3, 0)));

        repository.delete(quest);

        assertFalse(repository.has(quest));
        assertThrows(EntityNotFoundException.class, () -> repository.delete(quest));
    }

    @Test
    void byPlayer() {
        repository.add(new PlayerQuest(1, 3, 10));
        repository.add(new PlayerQuest(1, 4, 20));
        repository.add(new PlayerQuest(2, 3, 10));

        assertEquals(2, repository.byPlayer(1).size());
        assertEquals(1, repository.byPlayer(2).size());
        assertEquals(0, repository.byPlayer(5).size());
    }
}
