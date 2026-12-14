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

package fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.characteristic;

import fr.quatrevieux.araknemu.data.constant.Characteristic;
import fr.quatrevieux.araknemu.data.world.entity.environment.npc.ResponseAction;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.network.game.out.account.Stats;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResetCharacteristicsTest extends GameBaseCase {
    private ExplorationPlayer player;
    private ResetCharacteristics.Factory factory;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        player = explorationPlayer(); // level 50, 50 strength and 150 intelligence
        factory = new ResetCharacteristics.Factory(container.get(GameConfiguration.class).player());
        requestStack.clear();
    }

    @Test
    void factory() {
        assertEquals("RESET_STATS", factory.type());
        assertEquals(30, ((ResetCharacteristics) factory.create(new ResponseAction(7490, "RESET_STATS", "30"))).maxLevel());
        assertEquals(0, ((ResetCharacteristics) factory.create(new ResponseAction(7490, "RESET_STATS", ""))).maxLevel());
    }

    @Test
    void checkMaxLevel() {
        assertFalse(factory.create(new ResponseAction(7490, "RESET_STATS", "30")).check(player));
        assertTrue(factory.create(new ResponseAction(7490, "RESET_STATS", "50")).check(player));
        assertTrue(factory.create(new ResponseAction(7490, "RESET_STATS", "")).check(player));
    }

    @Test
    void apply() {
        player.player().properties().characteristics().base().add(Characteristic.VITALITY, 20);

        factory.create(new ResponseAction(7490, "RESET_STATS", "")).apply(player);

        assertEquals(0, player.player().properties().characteristics().base().get(Characteristic.STRENGTH));
        assertEquals(0, player.player().properties().characteristics().base().get(Characteristic.INTELLIGENCE));
        assertEquals(0, player.player().properties().characteristics().base().get(Characteristic.VITALITY));
        assertEquals(245, player.player().properties().characteristics().boostPoints()); // (50 - 1) * 5
        requestStack.assertOne(new Stats(player.player().properties()));
    }

    @Test
    void applyCanBeRepeated() {
        ResetCharacteristics action = new ResetCharacteristics(0, 5);

        action.apply(player);
        player.player().properties().characteristics().boostCharacteristic(Characteristic.STRENGTH);
        action.apply(player);

        assertEquals(0, player.player().properties().characteristics().base().get(Characteristic.STRENGTH));
        assertEquals(245, player.player().properties().characteristics().boostPoints());
    }
}
