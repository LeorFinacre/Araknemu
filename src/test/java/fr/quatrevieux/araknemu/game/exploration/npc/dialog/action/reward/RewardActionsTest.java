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
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import fr.quatrevieux.araknemu.network.game.out.info.ItemInformation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RewardActionsTest extends GameBaseCase {
    private ExplorationPlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        player = explorationPlayer();
        requestStack.clear();
    }

    @Test
    void scaledAmountFixed() {
        ScaledAmount amount = ScaledAmount.parse("500");

        assertEquals(500, amount.get(1));
        assertEquals(500, amount.get(200));
    }

    @Test
    void scaledAmountByLevel() {
        ScaledAmount amount = ScaledAmount.parse(" 100, 200,300 / 20 ");

        assertEquals(100, amount.get(1));
        assertEquals(100, amount.get(19));
        assertEquals(200, amount.get(20));
        assertEquals(200, amount.get(39));
        assertEquals(300, amount.get(40));
        assertEquals(300, amount.get(200));
    }

    @Test
    void scaledAmountInvalid() {
        assertThrows(NumberFormatException.class, () -> ScaledAmount.parse("foo"));
        assertThrows(IllegalArgumentException.class, () -> new ScaledAmount(Arrays.asList(), 20));
    }

    @Test
    void giveExperience() {
        GiveExperience.Factory factory = new GiveExperience.Factory();
        GiveExperience action = (GiveExperience) factory.create(new ResponseAction(1, "ADD_XP", "1300,8000/20"));
        long experience = player.player().properties().experience().current();
        long expected = player.player().properties().experience().level() < 20 ? 1300 : 8000;

        assertEquals("ADD_XP", factory.type());
        assertTrue(action.check(player));

        action.apply(player);

        assertEquals(experience + expected, player.player().properties().experience().current());
        requestStack.assertLast(ItemInformation.experienceEarned(expected));
    }

    @Test
    void giveKamas() {
        GiveKamas.Factory factory = new GiveKamas.Factory();
        GiveKamas action = (GiveKamas) factory.create(new ResponseAction(1, "ADD_KAMAS", "100,200/20"));
        long kamas = player.inventory().kamas();
        long expected = player.player().properties().experience().level() < 20 ? 100 : 200;

        assertEquals("ADD_KAMAS", factory.type());
        assertTrue(action.check(player));

        action.apply(player);

        assertEquals(kamas + expected, player.inventory().kamas());
        requestStack.assertLast(Information.kamasEarned(expected));
    }

    @Test
    void zeroAmountShouldDoNothing() {
        new GiveKamas.Factory().create(new ResponseAction(1, "ADD_KAMAS", "0")).apply(player);
        new GiveExperience.Factory().create(new ResponseAction(1, "ADD_XP", "0")).apply(player);

        requestStack.assertEmpty();
    }
}
