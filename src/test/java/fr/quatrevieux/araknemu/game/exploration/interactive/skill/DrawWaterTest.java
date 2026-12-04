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

package fr.quatrevieux.araknemu.game.exploration.interactive.skill;

import fr.arakne.utils.value.helper.RandomUtil;
import fr.quatrevieux.araknemu.data.world.entity.environment.InteractiveObjectTemplate;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObject;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.network.game.out.game.ObjectFrame;
import fr.quatrevieux.araknemu.network.game.out.info.QuantityGained;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DrawWaterTest extends GameBaseCase {
    private ScheduledExecutorService executor;
    private ExplorationPlayer player;
    private InteractiveObject object;
    private DrawWater skill;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushMaps().pushSubAreas().pushAreas().pushItemTemplates();
        dataSet.pushItemTemplate(new ItemTemplate(311, 48, "Eau potable", 1, new ArrayList<>(), 1, "", 0, "", 1));

        player = explorationPlayer();
        executor = Executors.newSingleThreadScheduledExecutor();
        object = new InteractiveObject(
            player.map().get(267),
            new InteractiveObjectTemplate(3801, "Puits", new int[] {102}, 1500, 100, 4),
            executor
        );
        skill = new DrawWater(container.get(ItemService.class), new RandomUtil());
        requestStack.clear();
    }

    @Override
    @AfterEach
    public void tearDown() throws fr.quatrevieux.araknemu.core.di.ContainerException {
        executor.shutdownNow();
        super.tearDown();
    }

    @Test
    void id() {
        assertEquals(102, skill.id());
    }

    @Test
    void start() {
        assertTrue(skill.start(player, object));

        assertEquals(InteractiveObject.STATE_IN_USE, object.state());
        assertFalse(object.interactive());
        requestStack.assertLast(new ObjectFrame(267, InteractiveObject.STATE_IN_USE, false));
    }

    @Test
    void startNotAvailable() {
        object.change(InteractiveObject.STATE_USED, false);

        assertFalse(skill.start(player, object));
    }

    @Test
    void end() throws InterruptedException {
        skill.start(player, object);
        skill.end(player, object);

        assertEquals(InteractiveObject.STATE_USED, object.state());
        assertFalse(object.available());

        InventoryEntry water = null;

        for (InventoryEntry entry : player.inventory()) {
            if (entry.templateId() == DrawWater.WATER_ITEM_ID) {
                water = entry;
            }
        }

        assertNotNull(water);
        assertTrue(water.quantity() >= 1 && water.quantity() <= 10);
        requestStack.assertOne(new ObjectFrame(267, InteractiveObject.STATE_USED, false));
        requestStack.assertLast(new QuantityGained(player.id(), water.quantity()));

        Thread.sleep(300);

        assertTrue(object.available());
        requestStack.assertLast(new ObjectFrame(267, InteractiveObject.STATE_RESPAWNING, true));
    }

    @Test
    void cancel() {
        skill.start(player, object);
        skill.cancel(player, object);

        assertTrue(object.available());
        requestStack.assertLast(new ObjectFrame(267, InteractiveObject.STATE_AVAILABLE, true));
    }
}
