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
import fr.quatrevieux.araknemu.data.world.entity.environment.npc.ResponseAction;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.Action;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AddAlignmentLevelTest extends GameBaseCase {
    private ExplorationPlayer player;
    private AddAlignmentLevel.Factory factory;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        player = explorationPlayer();
        factory = new AddAlignmentLevel.Factory();
    }

    @Test
    void factory() {
        assertEquals("ALIGNMENT_LEVEL", factory.type());

        assertThrows(IllegalArgumentException.class, () -> factory.create(new ResponseAction(1, "ALIGNMENT_LEVEL", "0")));
        assertThrows(IllegalArgumentException.class, () -> factory.create(new ResponseAction(1, "ALIGNMENT_LEVEL", "-5")));
    }

    @Test
    void notAligned() {
        assertFalse(factory.create(new ResponseAction(1, "ALIGNMENT_LEVEL", "10")).check(player));
    }

    @Test
    void addUpToMaxLevel() {
        player.player().properties().alignment().change(Alignment.MERCENARY);
        Action action = factory.create(new ResponseAction(1, "ALIGNMENT_LEVEL", "60"));

        assertTrue(action.check(player));
        action.apply(player);
        assertEquals(60, player.player().properties().alignment().level());
        assertEquals(38, player.player().properties().alignment().specialization());

        action.apply(player);
        assertEquals(100, player.player().properties().alignment().level());
        assertFalse(action.check(player));
    }
}
