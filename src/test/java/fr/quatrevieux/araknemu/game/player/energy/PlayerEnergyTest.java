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

package fr.quatrevieux.araknemu.game.player.energy;

import fr.quatrevieux.araknemu.data.living.entity.player.Player;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerEnergyTest {
    @Test
    void defaults() {
        PlayerEnergy energy = new PlayerEnergy(new Player(1));

        assertEquals(10000, energy.current());
        assertEquals(10000, energy.max());
        assertEquals(PlayerEnergy.State.ALIVE, energy.state());
        assertTrue(energy.alive());
        assertFalse(energy.tomb());
        assertFalse(energy.ghost());
        assertNull(energy.offlineSince());
    }

    @Test
    void withoutEnergyIsGhost() {
        Player entity = new Player(1);
        entity.setEnergy(0);

        PlayerEnergy energy = new PlayerEnergy(entity);

        assertTrue(energy.ghost());
        assertFalse(energy.alive());
    }

    @Test
    void add() {
        Player entity = new Player(1);
        entity.setEnergy(5000);
        PlayerEnergy energy = new PlayerEnergy(entity);

        assertEquals(1000, energy.add(1000));
        assertEquals(6000, energy.current());
        assertEquals(6000, entity.energy());

        assertEquals(4000, energy.add(5000));
        assertEquals(10000, energy.current());

        assertEquals(0, energy.add(100));
        assertEquals(10000, energy.current());
    }

    @Test
    void remove() {
        Player entity = new Player(1);
        PlayerEnergy energy = new PlayerEnergy(entity);

        assertEquals(1000, energy.remove(1000));
        assertEquals(9000, energy.current());
        assertTrue(energy.alive());

        assertEquals(9000, energy.remove(10000));
        assertEquals(0, energy.current());
        assertEquals(0, entity.energy());
        assertTrue(energy.tomb());

        assertEquals(0, energy.remove(10));
        assertEquals(0, energy.add(10));
        assertEquals(0, energy.current());
    }

    @Test
    void freeSoul() {
        PlayerEnergy energy = new PlayerEnergy(new Player(1));

        assertFalse(energy.freeSoul());
        assertTrue(energy.alive());

        energy.remove(10000);

        assertTrue(energy.freeSoul());
        assertTrue(energy.ghost());
        assertFalse(energy.freeSoul());
    }

    @Test
    void resurrect() {
        PlayerEnergy energy = new PlayerEnergy(new Player(1));

        assertFalse(energy.resurrect(1000));
        assertEquals(10000, energy.current());

        energy.remove(10000);
        assertTrue(energy.resurrect(1000));
        assertTrue(energy.alive());
        assertEquals(1000, energy.current());

        energy.remove(10000);
        energy.freeSoul();
        assertTrue(energy.resurrect(50000));
        assertEquals(10000, energy.current());
    }

    @Test
    void offlineSince() {
        Player entity = new Player(1);
        PlayerEnergy energy = new PlayerEnergy(entity);
        Instant now = Instant.now();

        energy.setOfflineSince(now);
        assertSame(now, energy.offlineSince());
        assertSame(now, entity.offlineSince());

        energy.setOfflineSince(null);
        assertNull(entity.offlineSince());
    }
}
