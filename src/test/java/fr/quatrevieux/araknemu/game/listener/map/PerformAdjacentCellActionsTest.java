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

package fr.quatrevieux.araknemu.game.listener.map;

import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.event.PlayerMoveFinished;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.AdjacentCellAction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class PerformAdjacentCellActionsTest extends GameBaseCase {
    private ExplorationPlayer player;
    private ExplorationMap map;
    private List<ExplorationPlayer> performed;
    private PerformAdjacentCellActions listener;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushMaps().pushSubAreas().pushAreas();
        player = explorationPlayer();
        map = player.map();
        performed = new ArrayList<>();

        listener = new PerformAdjacentCellActions(Arrays.asList(new TestAction(267), new TestAction(400)));
    }

    @Test
    void onAdjacentCell() {
        listener.on(new PlayerMoveFinished(player, map.get(281)));

        assertEquals(1, performed.size());
        assertSame(player, performed.get(0));
    }

    @Test
    void onFarCell() {
        listener.on(new PlayerMoveFinished(player, map.get(279)));

        assertEquals(0, performed.size());
    }

    @Test
    void event() {
        assertEquals(PlayerMoveFinished.class, listener.event());
    }

    private class TestAction implements AdjacentCellAction {
        private final int cell;

        private TestAction(int cell) {
            this.cell = cell;
        }

        @Override
        public void perform(ExplorationPlayer player) {
            performed.add(player);
        }

        @Override
        public int cell() {
            return cell;
        }
    }
}
