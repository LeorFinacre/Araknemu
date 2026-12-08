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

package fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.alignment;

import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.living.entity.player.Player;
import fr.quatrevieux.araknemu.data.world.entity.environment.npc.ResponseAction;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.Action;
import fr.quatrevieux.araknemu.game.player.alignment.PlayerAlignment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BecomeNeutralTest extends GameBaseCase {
    private ExplorationPlayer player;
    private PlayerAlignment alignment;
    private BecomeNeutral.Factory factory;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        player = explorationPlayer();
        alignment = player.player().properties().alignment();
        factory = new BecomeNeutral.Factory();

        alignment.change(Alignment.BONTARIAN);
        alignment.addHonor(1500); // Grade 3
        setChangedDaysAgo(20);
        player.inventory().addKamas(10000);
    }

    private void setChangedDaysAgo(int days) throws Exception {
        Player entity = readField(player.player(), "entity");
        entity.setAlignmentChangedAt(Instant.now().minus(Duration.ofDays(days)));
    }

    @Test
    void factory() {
        assertEquals("NEUTRAL", factory.type());
    }

    @Test
    void success() {
        long kamas = player.inventory().kamas();
        Action action = factory.create(new ResponseAction(1, "NEUTRAL", "3"));

        assertEquals(2000, alignment.neutralCost());
        assertTrue(action.check(player));
        action.apply(player);

        assertEquals(Alignment.NEUTRAL, alignment.side());
        assertEquals(kamas - 2000, player.inventory().kamas());
        assertEquals(0, alignment.daysSinceLastChange());
    }

    @Test
    void otherGrade() {
        assertFalse(factory.create(new ResponseAction(1, "NEUTRAL", "2")).check(player));
    }

    @Test
    void dishonor() {
        alignment.addDishonor(1);

        assertFalse(factory.create(new ResponseAction(1, "NEUTRAL", "3")).check(player));
    }

    @Test
    void changedRecently() throws Exception {
        setChangedDaysAgo(13);

        assertFalse(factory.create(new ResponseAction(1, "NEUTRAL", "3")).check(player));
    }

    @Test
    void notEnoughKamas() {
        player.inventory().removeKamas(player.inventory().kamas() - 1999);

        assertFalse(factory.create(new ResponseAction(1, "NEUTRAL", "3")).check(player));
    }

    @Test
    void mercenaryOrNeutral() {
        alignment.change(Alignment.MERCENARY);
        assertFalse(factory.create(new ResponseAction(1, "NEUTRAL", "1")).check(player));

        alignment.change(Alignment.NEUTRAL);
        assertFalse(factory.create(new ResponseAction(1, "NEUTRAL", "0")).check(player));
    }

    @Test
    void costs() throws Exception {
        long[] expected = {500, 1000, 2000, 4000, 8000, 16000, 32000, 64000, 128000, 256000};
        int[] honor = {0, 500, 1500, 3000, 5000, 7500, 10000, 12500, 15000, 17500};

        for (int i = 0; i < expected.length; ++i) {
            alignment.removeHonor(PlayerAlignment.MAX_HONOR);
            alignment.addHonor(honor[i]);
            assertEquals(expected[i], alignment.neutralCost(), "Grade " + (i + 1));
        }
    }
}
