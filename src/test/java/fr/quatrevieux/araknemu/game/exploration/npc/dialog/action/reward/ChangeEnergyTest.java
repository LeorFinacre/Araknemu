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

package fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.reward;

import fr.quatrevieux.araknemu.data.world.entity.environment.npc.ResponseAction;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.player.energy.EnergyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChangeEnergyTest extends GameBaseCase {
    private ExplorationPlayer player;
    private ChangeEnergy.Factory factory;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        player = explorationPlayer();
        factory = new ChangeEnergy.Factory(container.get(EnergyService.class));
    }

    @Test
    void loseAllShouldKillThePlayer() {
        assertEquals("ENERGY", factory.type());

        ChangeEnergy action = (ChangeEnergy) factory.create(new ResponseAction(1, "ENERGY", "-10000"));

        assertTrue(action.check(player));
        action.apply(player);

        assertTrue(player.player().properties().energy().tomb());
        assertFalse(action.check(player));
    }

    @Test
    void recover() {
        factory.create(new ResponseAction(1, "ENERGY", "-500")).apply(player);
        int energy = player.player().properties().energy().current();

        factory.create(new ResponseAction(1, "ENERGY", "200")).apply(player);

        assertEquals(energy + 200, player.player().properties().energy().current());
    }

    @Test
    void invalidArgument() {
        assertThrows(NumberFormatException.class, () -> factory.create(new ResponseAction(1, "ENERGY", "foo")));
    }
}
