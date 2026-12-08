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

import fr.quatrevieux.araknemu.game.admin.CommandTestCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class KamasTest extends CommandTestCase {
    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        command = new Kamas(gamePlayer(true));
    }

    @Test
    void add() throws Exception {
        execute("kamas", "1000");

        assertOutput("Add 1000 kamas to Bob (kamas = 16225)");
        assertEquals(16225, gamePlayer().inventory().kamas());
    }

    @Test
    void remove() throws Exception {
        execute("kamas", "--remove", "225");

        assertOutput("Remove 225 kamas from Bob (kamas = 15000)");
        assertEquals(15000, gamePlayer().inventory().kamas());
    }

    @Test
    void removeAlias() throws Exception {
        execute("kamas", "-r", "225");

        assertEquals(15000, gamePlayer().inventory().kamas());
    }

    @Test
    void removeMoreThanOwned() throws Exception {
        execute("kamas", "--remove", "100000");

        assertOutput("Remove 15225 kamas from Bob (kamas = 0)");
        assertEquals(0, gamePlayer().inventory().kamas());
    }

    @Test
    void removeWithoutKamas() throws Exception {
        gamePlayer().inventory().removeKamas(15225);

        execute("kamas", "--remove", "100");

        assertOutput("Remove 0 kamas from Bob (kamas = 0)");
    }

    @Test
    void zeroQuantity() throws Exception {
        execute("kamas", "0");

        assertOutput("The quantity must be a positive number");
        assertEquals(15225, gamePlayer().inventory().kamas());
    }

    @Test
    void help() {
        assertHelp(
            "kamas - Add or remove kamas of the player",
            "========================================",
            "SYNOPSIS",
                "\tkamas QUANTITY [--remove (-r)]",
            "OPTIONS",
                "\tQUANTITY : The kamas quantity. Must be a positive number.",
                "\t--remove (-r) : Remove the kamas instead of adding them. If the player has not enough kamas, all its kamas are removed.",
            "EXAMPLES",
                "\t@John kamas 1000         - Give 1000 kamas to John",
                "\t@John kamas --remove 500 - Remove 500 kamas from John",
            "PERMISSIONS",
                "\t[ACCESS, MANAGE_PLAYER]"
        );
    }
}
