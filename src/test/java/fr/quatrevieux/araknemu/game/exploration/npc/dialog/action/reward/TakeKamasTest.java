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
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.Action;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TakeKamasTest extends GameBaseCase {
    @Test
    void takeKamas() throws Exception {
        ExplorationPlayer player = explorationPlayer();
        TakeKamas.Factory factory = new TakeKamas.Factory();
        Action action = factory.create(new ResponseAction(1, "REM_KAMAS", "69"));
        long kamas = player.inventory().kamas();

        assertEquals("REM_KAMAS", factory.type());
        assertTrue(action.check(player));
        assertFalse(new TakeKamas((int) kamas + 1).check(player));

        action.apply(player);

        assertEquals(kamas - 69, player.inventory().kamas());
        requestStack.assertLast(new Information(46, 69));
    }

    @Test
    void invalidArgument() {
        assertThrows(IllegalArgumentException.class, () -> new TakeKamas.Factory().create(new ResponseAction(1, "REM_KAMAS", "-5")));
    }
}
