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
import fr.quatrevieux.araknemu.game.player.energy.EnergyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EnergyTest extends CommandTestCase {
    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushMaps().pushSubAreas().pushAreas();
        command = new Energy(gamePlayer(true), container.get(EnergyService.class));
    }

    @Test
    void add() throws Exception {
        gamePlayer().properties().energy().remove(2000);

        execute("energy", "1000");

        assertOutput("Add 1000 energy points to Bob (energy = 9000)");
        assertEquals(9000, gamePlayer().properties().energy().current());
    }

    @Test
    void remove() throws Exception {
        execute("energy", "--remove", "500");

        assertOutput("Remove 500 energy points from Bob (energy = 9500)");
    }

    @Test
    void removeAllShouldBecomeTomb() throws Exception {
        explorationPlayer();

        execute("energy", "-r", "20000");

        assertOutput("Remove 10000 energy points from Bob (energy = 0)");
        assertTrue(gamePlayer().properties().energy().tomb());
    }

    @Test
    void zeroQuantity() throws Exception {
        execute("energy", "0");

        assertOutput("The quantity must be a positive number");
    }

    @Test
    void dead() throws Exception {
        gamePlayer().properties().energy().remove(10000);

        execute("energy", "100");

        assertOutput("The player is dead: use --resurrect");
    }

    @Test
    void resurrect() throws Exception {
        explorationPlayer();
        gamePlayer().properties().energy().remove(10000);

        execute("energy", "--resurrect");

        assertOutput("Bob is resurrected (energy = 1000)");
        assertTrue(gamePlayer().properties().energy().alive());
    }

    @Test
    void resurrectAlive() throws Exception {
        explorationPlayer();

        execute("energy", "--resurrect");

        assertOutput("The player is not dead");
    }

    @Test
    void resurrectNotExploring() throws Exception {
        gamePlayer().properties().energy().remove(10000);

        execute("energy", "--resurrect");

        assertOutput("The player must be exploring");
    }
}
