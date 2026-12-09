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
package fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.passage;

import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OpenPassageTest extends GameBaseCase {
    private ExplorationPlayer player;
    private Passage passage;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();
        dataSet.pushMaps().pushSubAreas().pushAreas();

        player = explorationPlayer();
        passage = new Passage(new int[] {267}, new int[] {280}, Duration.ofSeconds(120), Executors.newSingleThreadScheduledExecutor());
    }

    @Test
    void getters() {
        OpenPassage action = new OpenPassage(274, passage);

        assertEquals(274, action.cell());
        assertSame(passage, action.passage());
        assertEquals(0, action.plates().length);
    }

    @Test
    void perform() {
        new OpenPassage(274, passage).perform(player);

        assertTrue(passage.opened());
        passage.close(player.map());
    }

    @Test
    void performWithPlatesShouldNotOpenIfAPlateIsEmpty() {
        OpenPassage action = new OpenPassage(100, passage, new int[] {100, 101});

        player.changeCell(100);
        action.perform(player);

        assertFalse(passage.opened());
    }

    @Test
    void performWithPlatesShouldOpenWhenAllPlatesAreOccupied() throws Exception {
        ExplorationMap map = player.map();
        ExplorationPlayer second = makeOtherExplorationPlayer();

        player.changeCell(100);
        OpenPassage first = new OpenPassage(100, passage, new int[] {100, 101});
        first.perform(player);
        assertFalse(passage.opened());

        second.changeMap(map, 101);
        new OpenPassage(101, passage, new int[] {100, 101}).perform(second);

        assertTrue(passage.opened());
        passage.close(map);
    }
}
