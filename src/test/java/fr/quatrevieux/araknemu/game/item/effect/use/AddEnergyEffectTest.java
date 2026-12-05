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

package fr.quatrevieux.araknemu.game.item.effect.use;

import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.item.effect.UseEffect;
import fr.quatrevieux.araknemu.game.player.energy.EnergyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AddEnergyEffectTest extends GameBaseCase {
    private AddEnergyEffect handler;
    private ExplorationPlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        handler = new AddEnergyEffect(() -> container.get(EnergyService.class));
        player = explorationPlayer();
    }

    @Test
    void check() {
        UseEffect effect = new UseEffect(handler, Effect.ADD_ENERGY_POINTS, new int[] {500, 0, 0});

        assertFalse(handler.check(effect, player));

        player.player().properties().energy().remove(1000);
        assertTrue(handler.check(effect, player));

        player.player().properties().energy().remove(10000);
        assertFalse(handler.check(effect, player));
    }

    @Test
    void checkTarget() {
        UseEffect effect = new UseEffect(handler, Effect.ADD_ENERGY_POINTS, new int[] {500, 0, 0});

        assertFalse(handler.checkTarget(effect, player, null, null));

        player.player().properties().energy().remove(1000);
        assertTrue(handler.checkTarget(effect, player, player, null));
    }

    @Test
    void apply() {
        player.player().properties().energy().remove(1000);

        handler.apply(new UseEffect(handler, Effect.ADD_ENERGY_POINTS, new int[] {500, 0, 0}), player);

        assertEquals(9500, player.player().properties().energy().current());
    }
}
