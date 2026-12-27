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

package fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.prison;

import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.world.entity.environment.MapTrigger;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.CellAction;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.passage.PassageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FreePrisonersFactoryTest {
    private PassageService passageService;
    private FreePrisonersFactory factory;

    @BeforeEach
    void setUp() {
        passageService = new PassageService(Executors.newSingleThreadScheduledExecutor());
        factory = new FreePrisonersFactory(passageService, () -> null, () -> null);
    }

    @Test
    void create() {
        CellAction action = factory.create(new MapTrigger(6172, 269, FreePrisoners.ACTION_ID, "6171;312;312;60", ""));

        assertInstanceOf(FreePrisoners.class, action);
        assertEquals(269, action.cell());
        assertEquals(Alignment.BRAKMARIAN, ((FreePrisoners) action).prison());

        // The bars are a passage of the prison map
        assertSame(passageService.register(6171, 312, new int[0], new int[0], Duration.ZERO), ((FreePrisoners) action).bars());
        assertTrue(passageService.locked(6171, 312));

        assertEquals(Alignment.BONTARIAN, ((FreePrisoners) factory.create(new MapTrigger(6165, 249, FreePrisoners.ACTION_ID, "6164;327;327;60", ""))).prison());
    }

    @Test
    void createNotAPrison() {
        assertThrows(IllegalArgumentException.class, () -> factory.create(new MapTrigger(6172, 269, FreePrisoners.ACTION_ID, "10340;312;312;60", "")));
    }
}
