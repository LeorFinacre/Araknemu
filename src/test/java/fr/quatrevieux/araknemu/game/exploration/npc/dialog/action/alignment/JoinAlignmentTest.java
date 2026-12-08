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

class JoinAlignmentTest extends GameBaseCase {
    private ExplorationPlayer player;
    private JoinAlignment.Factory factory;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        player = explorationPlayer();
        factory = new JoinAlignment.Factory();
    }

    @Test
    void factory() {
        assertEquals("ALIGNMENT", factory.type());

        assertThrows(IllegalArgumentException.class, () -> factory.create(new ResponseAction(1, "ALIGNMENT", "-1")));
        assertThrows(IllegalArgumentException.class, () -> factory.create(new ResponseAction(1, "ALIGNMENT", "4")));
    }

    @Test
    void join() {
        Action action = factory.create(new ResponseAction(1, "ALIGNMENT", "2"));

        assertTrue(action.check(player));
        action.apply(player);

        assertEquals(Alignment.BRAKMARIAN, player.player().properties().alignment().side());
        assertFalse(action.check(player));
    }

    @Test
    void becomeNeutral() {
        player.player().properties().alignment().change(Alignment.BONTARIAN);
        Action action = factory.create(new ResponseAction(1, "ALIGNMENT", "0"));

        assertTrue(action.check(player));
        action.apply(player);

        assertEquals(Alignment.NEUTRAL, player.player().properties().alignment().side());
    }
}
