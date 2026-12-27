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

import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PositionConditionsTest extends GameBaseCase {
    private ConditionParser parser;
    private GamePlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        parser = container.get(ConditionParser.class);
        player = gamePlayer();
    }

    @Test
    void map() {
        player.setPosition(new Position(8338, 88));

        assertTrue(parser.parse("Mp=8338").check(player));
        assertFalse(parser.parse("Mp!8338").check(player));
        assertFalse(parser.parse("Mp=8340").check(player));
        assertTrue(parser.parse("Mp!8340").check(player));
        assertTrue(parser.parse("Mp=8338&PO!7373").check(player));
    }

    @Test
    void invalidOperatorIsIgnored() {
        player.setPosition(new Position(8340, 88));

        assertTrue(parser.parse("Mp>8338").check(player));
    }
}
