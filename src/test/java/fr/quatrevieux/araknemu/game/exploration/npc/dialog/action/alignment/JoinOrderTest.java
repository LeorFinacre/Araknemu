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

class JoinOrderTest extends GameBaseCase {
    private ExplorationPlayer player;
    private JoinOrder.Factory factory;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        player = explorationPlayer();
        factory = new JoinOrder.Factory();
    }

    @Test
    void factory() {
        assertEquals("JOIN_ORDER", factory.type());

        assertThrows(IllegalArgumentException.class, () -> factory.create(new ResponseAction(1, "JOIN_ORDER", "0")));
        assertThrows(IllegalArgumentException.class, () -> factory.create(new ResponseAction(1, "JOIN_ORDER", "10")));
        assertThrows(IllegalArgumentException.class, () -> factory.create(new ResponseAction(1, "JOIN_ORDER", "foo")));
    }

    @Test
    void notAligned() {
        assertFalse(factory.create(new ResponseAction(1, "JOIN_ORDER", "2")).check(player));
    }

    @Test
    void orderOfAnotherAlignment() {
        player.player().properties().alignment().change(Alignment.BRAKMARIAN);

        assertFalse(factory.create(new ResponseAction(1, "JOIN_ORDER", "2")).check(player));
        assertFalse(factory.create(new ResponseAction(1, "JOIN_ORDER", "5")).check(player));
    }

    @Test
    void join() {
        player.player().properties().alignment().change(Alignment.BRAKMARIAN);
        Action action = factory.create(new ResponseAction(1, "JOIN_ORDER", "6"));

        assertTrue(action.check(player));
        action.apply(player);

        assertEquals(6, player.player().properties().alignment().order());
        assertFalse(action.check(player));
    }
}
