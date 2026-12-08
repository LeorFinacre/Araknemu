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

class HonorTest extends CommandTestCase {
    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        command = new Honor(gamePlayer(true));
    }

    @Test
    void notAligned() throws Exception {
        execute("honor", "100");

        assertOutput("The player is not aligned");
    }

    @Test
    void zeroQuantity() throws Exception {
        execute("honor", "0");

        assertOutput("The quantity must be a positive number");
    }

    @Test
    void addAndRemove() throws Exception {
        gamePlayer().properties().alignment().change(Alignment.BONTARIAN);

        execute("honor", "1500");
        assertOutput("Honor of Bob : 1500 (grade 3)");

        execute("honor", "--remove", "1000");
        assertOutput("Honor of Bob : 500 (grade 2)");
    }

    @Test
    void dishonor() throws Exception {
        gamePlayer().properties().alignment().change(Alignment.BONTARIAN);

        execute("honor", "--dishonor", "10");
        assertOutput("Dishonor of Bob : 10");

        execute("honor", "-d", "-r", "4");
        assertOutput("Dishonor of Bob : 6");
        assertEquals(6, gamePlayer().properties().alignment().dishonor());
    }
}
