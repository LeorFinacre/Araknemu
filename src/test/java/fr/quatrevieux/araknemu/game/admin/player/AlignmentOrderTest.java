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

class AlignmentOrderTest extends CommandTestCase {
    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        command = new AlignmentOrder(gamePlayer(true));
    }

    @Test
    void notAligned() throws Exception {
        execute("order", "--level", "20");

        assertOutput("The player is not aligned");
    }

    @Test
    void display() throws Exception {
        gamePlayer().properties().alignment().change(Alignment.BONTARIAN);

        execute("order");
        assertOutput("Bob : alignment level 0, order 1, specialization 1");
    }

    @Test
    void levelAndJoin() throws Exception {
        gamePlayer().properties().alignment().change(Alignment.BONTARIAN);

        execute("order", "--level", "40", "--join", "4");
        assertOutput("Bob : alignment level 40, order 4, specialization 14");
        assertEquals(40, gamePlayer().properties().alignment().level());

        execute("order", "--leave");
        assertOutput("Bob : alignment level 40, order 1, specialization 1");
    }

    @Test
    void invalidLevel() throws Exception {
        gamePlayer().properties().alignment().change(Alignment.BONTARIAN);

        execute("order", "--level", "101");
        assertOutput("The alignment level must be between 0 and 100");
    }

    @Test
    void orderCannotBeJoined() throws Exception {
        gamePlayer().properties().alignment().change(Alignment.BONTARIAN);

        execute("order", "--join", "7");
        assertOutput("The order 7 cannot be joined by Bob");
    }
}
