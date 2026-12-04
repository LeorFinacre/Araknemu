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

import fr.arakne.utils.maps.constant.CellMovement;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.network.game.out.game.ObjectFrame;
import fr.quatrevieux.araknemu.network.game.out.game.UpdateCells;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PassageTest extends GameBaseCase {
    private ScheduledExecutorService executor;
    private ExplorationMap map;
    private Passage passage;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushMaps().pushSubAreas().pushAreas();
        map = explorationPlayer().map();
        executor = Executors.newSingleThreadScheduledExecutor();
        passage = new Passage(new int[] {267}, new int[] {280, 279}, Duration.ofMillis(100), executor);
        requestStack.clear();
    }

    @Override
    @AfterEach
    public void tearDown() throws fr.quatrevieux.araknemu.core.di.ContainerException {
        executor.shutdownNow();
        super.tearDown();
    }

    @Test
    void initialState() {
        assertFalse(passage.opened());
        assertTrue(passage.locks(280));
        assertTrue(passage.locks(279));
        assertFalse(passage.locks(267));
        assertFalse(passage.locks(300));
    }

    @Test
    void open() {
        assertTrue(passage.open(map));

        assertTrue(passage.opened());
        assertFalse(passage.locks(280));
        assertFalse(passage.locks(279));

        requestStack.assertAll(
            opened(),
            new ObjectFrame(267, Passage.FRAME_OPENING)
        );
    }

    @Test
    void openAlreadyOpened() {
        passage.open(map);
        requestStack.clear();

        assertFalse(passage.open(map));
        requestStack.assertEmpty();
    }

    @Test
    void opens() {
        assertFalse(passage.opens(280));

        passage.open(map);

        assertTrue(passage.opens(280));
        assertTrue(passage.opens(279));
        assertFalse(passage.opens(267));
    }

    @Test
    void close() {
        passage.open(map);
        requestStack.clear();

        passage.close(map);

        assertFalse(passage.opened());
        assertTrue(passage.locks(280));

        requestStack.assertAll(
            closed(),
            new ObjectFrame(267, Passage.FRAME_CLOSING)
        );
    }

    @Test
    void closeAlreadyClosed() {
        passage.close(map);

        requestStack.assertEmpty();
    }

    @Test
    void closeAutomaticallyAfterDuration() throws InterruptedException {
        passage.open(map);

        Thread.sleep(300);

        assertFalse(passage.opened());
        requestStack.assertLast(new ObjectFrame(267, Passage.FRAME_CLOSING));
    }

    @Test
    void packets() {
        assertEquals(1, passage.packets(map).size());
        assertEquals(closed().toString(), passage.packets(map).iterator().next().toString());

        passage.open(map);

        List<String> packets = new ArrayList<>();
        passage.packets(map).forEach(packet -> packets.add(packet.toString()));

        assertEquals(2, packets.size());
        assertEquals(opened().toString(), packets.get(0));
        assertEquals(new ObjectFrame(267, Passage.FRAME_OPENED).toString(), packets.get(1));
    }

    @Test
    void packetsWithoutCells() {
        Passage passage = new Passage(new int[] {267}, new int[0], Duration.ofMillis(100), executor);

        assertEquals(0, passage.packets(map).size());
    }

    private UpdateCells opened() {
        return new UpdateCells(
            UpdateCells.Data.fromProperties(280, false, UpdateCells.MOVEMENT.set(CellMovement.DEFAULT)),
            UpdateCells.Data.fromProperties(279, false, UpdateCells.MOVEMENT.set(map.template().cells()[279].movement()))
        );
    }

    private UpdateCells closed() {
        return new UpdateCells(
            UpdateCells.Data.fromProperties(280, false, UpdateCells.MOVEMENT.set(CellMovement.NOT_WALKABLE)),
            UpdateCells.Data.fromProperties(279, false, UpdateCells.MOVEMENT.set(CellMovement.NOT_WALKABLE))
        );
    }
}
