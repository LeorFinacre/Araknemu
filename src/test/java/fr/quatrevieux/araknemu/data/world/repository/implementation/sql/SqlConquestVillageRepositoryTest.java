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
import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.data.world.entity.conquest.ConquestVillage;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqlConquestVillageRepositoryTest extends GameBaseCase {
    private SqlConquestVillageRepository repository;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.use(ConquestVillage.class);
        repository = new SqlConquestVillageRepository(new ConnectionPoolExecutor(app.database().get("game")));
    }

    private ConquestVillage village(int id) {
        return new ConquestVillage(id, new int[0], new Position(0, 0), Alignment.NONE);
    }

    @Test
    void getNotFound() {
        assertThrows(EntityNotFoundException.class, () -> repository.get(village(404)));
    }

    @Test
    void getFound() throws Exception {
        dataSet.pushConquestVillage(new ConquestVillage(120, new int[] {108, 111, 115, 120}, new Position(8325, 239), Alignment.BONTARIAN));

        ConquestVillage village = repository.get(village(120));

        assertEquals(120, village.id());
        assertArrayEquals(new int[] {108, 111, 115, 120}, village.subAreas());
        assertEquals(new Position(8325, 239), village.prismPosition());
        assertEquals(Alignment.BONTARIAN, village.defaultAlignment());
    }

    @Test
    void has() throws Exception {
        assertFalse(repository.has(village(120)));

        dataSet.pushConquestVillage(new ConquestVillage(120, new int[] {120}, new Position(8325, 239), Alignment.BONTARIAN));

        assertTrue(repository.has(village(120)));
    }

    @Test
    void all() throws Exception {
        dataSet.pushConquestVillage(new ConquestVillage(120, new int[] {120}, new Position(8325, 239), Alignment.BONTARIAN));
        dataSet.pushConquestVillage(new ConquestVillage(477, new int[] {468, 477}, new Position(11197, 254), Alignment.NEUTRAL));

        assertEquals(2, repository.all().size());
    }
}
