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

package fr.quatrevieux.araknemu.game.condition;

import fr.quatrevieux.araknemu.game.player.GamePlayer;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConditionParserTest {
    private ConditionParser parser;
    private Logger logger;
    private GamePlayer player;

    @BeforeEach
    void setUp() {
        logger = Mockito.mock(Logger.class);
        player = Mockito.mock(GamePlayer.class);
        parser = new ConditionParser(logger);

        // "AA" is the value 5, "BB" is the value 10
        parser.register("AA", (operator, value) -> {
            long expected = Long.parseLong(value);

            return p -> ConditionParser.compare(operator, 5, expected);
        });
        parser.register("BB", (operator, value) -> {
            long expected = Long.parseLong(value);

            return p -> ConditionParser.compare(operator, 10, expected);
        });
    }

    @Test
    void emptyConditions() {
        assertSame(PlayerCondition.TRUE, parser.parse(null));
        assertSame(PlayerCondition.TRUE, parser.parse(""));
        assertSame(PlayerCondition.TRUE, parser.parse(" "));
        assertSame(PlayerCondition.TRUE, parser.parse("0"));
        assertSame(PlayerCondition.TRUE, parser.parse("-1"));
    }

    @Test
    void operators() {
        assertTrue(parser.parse("AA=5").check(player));
        assertFalse(parser.parse("AA=4").check(player));
        assertTrue(parser.parse("AA!4").check(player));
        assertFalse(parser.parse("AA!5").check(player));
        assertTrue(parser.parse("AA>4").check(player));
        assertFalse(parser.parse("AA>5").check(player));
        assertTrue(parser.parse("AA<6").check(player));
        assertFalse(parser.parse("AA<5").check(player));
    }

    @Test
    void andOr() {
        assertTrue(parser.parse("AA=5&BB=10").check(player));
        assertFalse(parser.parse("AA=5&BB=9").check(player));
        assertTrue(parser.parse("AA=4|BB=10").check(player));
        assertFalse(parser.parse("AA=4|BB=9").check(player));
        assertTrue(parser.parse("AA=4&BB=10|AA=5").check(player));
        assertFalse(parser.parse("AA=4&BB=10|AA=6").check(player));
    }

    @Test
    void unknownOrInvalidTermsAreIgnored() {
        assertTrue(parser.parse("ZZ=5").check(player));
        assertTrue(parser.parse("ZZ=5&AA=5").check(player));
        assertFalse(parser.parse("ZZ=5&AA=4").check(player));
        assertTrue(parser.parse("AA=foo").check(player));
        assertTrue(parser.parse("AA").check(player));

        Mockito.verify(logger).warn("Unsupported condition {} in \"{}\" : ignored", "ZZ=5", "ZZ=5");
        Mockito.verify(logger).warn("Invalid condition {} in \"{}\" : ignored", "AA=foo", "AA=foo");
    }

    @Test
    void invalidOperator() {
        assertThrows(IllegalArgumentException.class, () -> ConditionParser.compare('~', 1, 1));
        assertThrows(IllegalArgumentException.class, () -> ConditionParser.is('>', true));
        assertTrue(ConditionParser.is('=', true));
        assertTrue(ConditionParser.is('!', false));
    }
}
