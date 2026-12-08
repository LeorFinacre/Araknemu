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

package fr.quatrevieux.araknemu.game.admin.player;

import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.game.admin.CommandTestCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ChangeAlignmentTest extends CommandTestCase {
    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        command = new ChangeAlignment(gamePlayer(true));
    }

    @Test
    void change() throws Exception {
        execute("alignment", "Mercenary");

        assertOutput("Bob is now mercenary");
        assertEquals(Alignment.MERCENARY, gamePlayer().properties().alignment().side());

        execute("alignment", "neutral");
        assertEquals(Alignment.NEUTRAL, gamePlayer().properties().alignment().side());
    }

    @Test
    void invalid() throws Exception {
        execute("alignment", "foo");

        assertOutput("Invalid alignment foo : use neutral, bontarian, brakmarian or mercenary");
        assertEquals(Alignment.NEUTRAL, gamePlayer().properties().alignment().side());
    }
}
