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

package fr.quatrevieux.araknemu.game.conquest;

import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.game.condition.ConditionParser;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConquestConditionsTest {
    private ConquestService service;
    private ConditionParser parser;
    private GamePlayer player;
    private Logger logger;

    @BeforeEach
    void setUp() {
        service = Mockito.mock(ConquestService.class);
        parser = ConquestConditions.register(new ConditionParser(logger = Mockito.mock(Logger.class)), () -> service);
        player = Mockito.mock(GamePlayer.class);
    }

    @Test
    void withoutMinority() {
        Mockito.when(service.worldBalance(Alignment.BONTARIAN)).thenReturn(50.0);
        Mockito.when(service.worldBalance(Alignment.BRAKMARIAN)).thenReturn(50.0);

        assertFalse(parser.parse("Am=1").check(player));
        assertFalse(parser.parse("Am=2").check(player));
        assertTrue(parser.parse("Am!1").check(player));
        assertTrue(parser.parse("Am!2").check(player));
    }

    @Test
    void bontariansMinority() {
        Mockito.when(service.worldBalance(Alignment.BONTARIAN)).thenReturn(30.0);
        Mockito.when(service.worldBalance(Alignment.BRAKMARIAN)).thenReturn(70.0);

        assertTrue(parser.parse("Am=1").check(player));
        assertFalse(parser.parse("Am=2").check(player));
        assertTrue(parser.parse("Am!2").check(player));
    }

    @Test
    void brakmariansMinority() {
        Mockito.when(service.worldBalance(Alignment.BONTARIAN)).thenReturn(70.0);
        Mockito.when(service.worldBalance(Alignment.BRAKMARIAN)).thenReturn(30.0);

        assertFalse(parser.parse("Am=1").check(player));
        assertTrue(parser.parse("Am=2").check(player));
    }

    @Test
    void invalidAlignment() {
        parser.parse("Am=0");
        parser.parse("Am=3");

        Mockito.verify(logger, Mockito.times(2)).warn(Mockito.eq("Invalid condition {} in \"{}\" : ignored"), Mockito.anyString(), Mockito.anyString());
    }
}
