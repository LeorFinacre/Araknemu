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

package fr.quatrevieux.araknemu.game.exploration.interactive;

import fr.quatrevieux.araknemu.data.world.entity.environment.InteractiveObjectTemplate;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.network.game.out.game.ObjectFrame;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InteractiveObjectTest extends GameBaseCase {
    private ScheduledExecutorService executor;
    private InteractiveObjectTemplate template;
    private ExplorationMap map;
    private InteractiveObject object;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushMaps().pushSubAreas().pushAreas();
        map = explorationPlayer().map();
        executor = Executors.newSingleThreadScheduledExecutor();
        template = new InteractiveObjectTemplate(3801, "Puits", new int[] {102}, 1500, 100, 4);
        object = new InteractiveObject(map.get(267), template, executor);
        requestStack.clear();
    }

    @Override
    @AfterEach
    public void tearDown() throws fr.quatrevieux.araknemu.core.di.ContainerException {
        executor.shutdownNow();
        super.tearDown();
    }

    @Test
    void getters() {
        assertEquals(map.get(267), object.cell());
        assertSame(map, object.map());
        assertSame(template, object.template());
        assertEquals(InteractiveObject.STATE_AVAILABLE, object.state());
        assertTrue(object.interactive());
        assertTrue(object.available());
        assertTrue(object.hasSkill(102));
        assertFalse(object.hasSkill(44));
        assertEquals("GDF|267;1;1", object.frame().toString());
    }

    @Test
    void use() {
        assertTrue(object.use(InteractiveObject.STATE_IN_USE));

        assertEquals(InteractiveObject.STATE_IN_USE, object.state());
        assertFalse(object.interactive());
        assertFalse(object.available());
        requestStack.assertLast(new ObjectFrame(267, InteractiveObject.STATE_IN_USE, false));

        requestStack.clear();
        assertFalse(object.use(InteractiveObject.STATE_IN_USE));
        requestStack.assertEmpty();
    }

    @Test
    void change() {
        object.change(InteractiveObject.STATE_USED, false);

        assertEquals(InteractiveObject.STATE_USED, object.state());
        assertFalse(object.available());
        requestStack.assertLast(new ObjectFrame(267, InteractiveObject.STATE_USED, false));
    }

    @Test
    void reset() {
        object.change(InteractiveObject.STATE_USED, false);
        object.reset(InteractiveObject.STATE_RESPAWNING);

        assertTrue(object.available());
        assertEquals(InteractiveObject.STATE_AVAILABLE, object.state());
        requestStack.assertLast(new ObjectFrame(267, InteractiveObject.STATE_RESPAWNING, true));
    }

    @Test
    void respawn() throws InterruptedException {
        object.change(InteractiveObject.STATE_USED, false);
        object.respawn(InteractiveObject.STATE_RESPAWNING);

        assertFalse(object.available());

        Thread.sleep(300);

        assertTrue(object.available());
        requestStack.assertLast(new ObjectFrame(267, InteractiveObject.STATE_RESPAWNING, true));
    }

    @Test
    void respawnRandomDelay() throws InterruptedException {
        object = new InteractiveObject(object.cell(), new InteractiveObjectTemplate(7500, "Frêne", new int[] {6}, 0, 100, 200, 4), executor);
        object.change(InteractiveObject.STATE_USED, false);
        object.respawn(InteractiveObject.STATE_RESPAWNING);

        Thread.sleep(50);
        assertFalse(object.available());

        Thread.sleep(350);
        assertTrue(object.available());
    }

    @Test
    void frameOfUsedObjectShouldNotReplayTheAnimation() {
        object.change(InteractiveObject.STATE_USED, false);

        requestStack.assertLast("GDF|267;3;0");
        assertEquals("GDF|267;4;0", object.frame().toString());
    }

    @Test
    void templateRespawnMax() {
        assertEquals(100, template.respawnMax());
        assertEquals(100, new InteractiveObjectTemplate(7500, "Frêne", new int[] {6}, 0, 100, 50, 4).respawnMax());
        assertEquals(200, new InteractiveObjectTemplate(7500, "Frêne", new int[] {6}, 0, 100, 200, 4).respawnMax());
    }
}
