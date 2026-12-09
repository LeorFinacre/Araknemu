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
package fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.passage;

import fr.quatrevieux.araknemu.data.world.entity.environment.MapTrigger;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.CellAction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OpenPassageFactoryTest {
    private PassageService service;
    private OpenPassageFactory factory;

    @BeforeEach
    void setUp() {
        service = new PassageService(Executors.newSingleThreadScheduledExecutor());
        factory = new OpenPassageFactory(service);
    }

    @Test
    void create() {
        CellAction action = factory.create(new MapTrigger(1663, 274, OpenPassage.ACTION_ID, "153;138,139;120", ""));

        assertInstanceOf(OpenPassage.class, action);
        assertEquals(274, action.cell());
        assertSame(service.register(1663, 274, new int[0], new int[0], Duration.ZERO), ((OpenPassage) action).passage());
        assertTrue(service.locked(1663, 138));
        assertTrue(service.locked(1663, 139));
        assertFalse(service.locked(1663, 153));
    }

    @Test
    void createTwiceShouldReuseThePassage() {
        OpenPassage first = (OpenPassage) factory.create(new MapTrigger(1663, 274, OpenPassage.ACTION_ID, "153;138;120", ""));
        OpenPassage second = (OpenPassage) factory.create(new MapTrigger(1663, 274, OpenPassage.ACTION_ID, "153;138;120", ""));

        assertSame(first.passage(), second.passage());
    }

    @Test
    void createWithPlatesShouldShareThePassageBetweenPlates() {
        OpenPassage first = (OpenPassage) factory.create(new MapTrigger(10352, 299, OpenPassage.ACTION_ID, "98;98;120;299,355,327", ""));
        OpenPassage second = (OpenPassage) factory.create(new MapTrigger(10352, 355, OpenPassage.ACTION_ID, "98;98;120;299,355,327", ""));

        assertEquals(299, first.cell());
        assertEquals(355, second.cell());
        assertSame(first.passage(), second.passage());
        assertTrue(service.locked(10352, 98));
        assertArrayEquals(new int[] {299, 355, 327}, first.plates());
    }

    @Test
    void createInvalidArguments() {
        assertThrows(RuntimeException.class, () -> factory.create(new MapTrigger(1663, 274, OpenPassage.ACTION_ID, "153;138", "")));
        assertThrows(RuntimeException.class, () -> factory.create(new MapTrigger(1663, 275, OpenPassage.ACTION_ID, "a;138;120", "")));
    }
}
