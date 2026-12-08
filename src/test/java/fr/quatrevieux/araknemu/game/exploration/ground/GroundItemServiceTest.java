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

package fr.quatrevieux.araknemu.game.exploration.ground;

import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.activity.ActivityService;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.cell.ExplorationMapCell;
import fr.quatrevieux.araknemu.game.exploration.map.event.MapLoaded;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.listener.map.ground.PickUpGroundItem;
import fr.quatrevieux.araknemu.game.listener.map.ground.SendGroundItemAdded;
import fr.quatrevieux.araknemu.game.listener.map.ground.SendGroundItemRemoved;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.network.game.out.game.GroundItems;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GroundItemServiceTest extends GameBaseCase {
    private GroundItemService service;
    private ExplorationPlayer player;
    private ExplorationMap map;
    private InventoryEntry entry;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushItemTemplates();
        service = container.get(GroundItemService.class);
        player = explorationPlayer();
        map = player.map();
        entry = player.inventory().add(container.get(ItemService.class).create(40), 10);
        requestStack.clear();
    }

    @Test
    void listeners() {
        Listener[] listeners = service.listeners();

        assertEquals(1, listeners.length);
        assertEquals(MapLoaded.class, listeners[0].event());

        listeners[0].on(new MapLoaded(map));

        assertTrue(map.dispatcher().has(PickUpGroundItem.class));
        assertTrue(map.dispatcher().has(SendGroundItemAdded.class));
        assertTrue(map.dispatcher().has(SendGroundItemRemoved.class));
    }

    @Test
    void dropPartialQuantity() {
        GroundItem item = service.drop(player, entry.id(), 3);

        assertSame(entry.item(), item.item());
        assertEquals(3, item.quantity());
        assertEquals(7, entry.quantity());
        assertEquals(1, player.cell().coordinate().distance(item.cell()));
        assertSame(item, service.get(item.cell()));
        assertEquals(Arrays.asList(item), new ArrayList<>(service.items(map)));

        requestStack.assertLast(GroundItems.add(item));
    }

    @Test
    void dropAllQuantityShouldRemoveTheEntry() {
        service.drop(player, entry.id(), 10);

        assertFalse(player.inventory().stream().anyMatch(other -> other.id() == entry.id()));
    }

    @Test
    void dropShouldUseAnotherCellWhenTheNearestOneHasAnItem() {
        GroundItem first = service.drop(player, entry.id(), 1);
        GroundItem second = service.drop(player, entry.id(), 1);

        assertFalse(first.cell().equals(second.cell()));
        assertEquals(2, service.items(map).size());
    }

    @Test
    void dropShouldNotUseTriggerOrOccupiedCells() {
        Set<Integer> cells = new HashSet<>();

        for (int i = 0; i < 4; ++i) {
            ExplorationMapCell cell = service.drop(player, entry.id(), 1).cell();

            assertTrue(cell.free());
            assertTrue(cells.add(cell.id()));
            assertTrue(player.cell().coordinate().distance(cell) <= GroundItemService.MAX_DROP_DISTANCE);
        }
    }

    @Test
    void dropNoFreeCell() {
        entry.add(100);

        GroundItemException exception = assertThrows(GroundItemException.class, () -> {
            for (int i = 0; i < 100; ++i) {
                service.drop(player, entry.id(), 1);
            }
        });

        assertEquals(GroundItemException.Reason.NO_FREE_CELL, exception.reason());
    }

    @Test
    void dropErrors() throws Exception {
        assertReason(() -> service.drop(player, 404, 1));
        assertReason(() -> service.drop(player, entry.id(), 0));
        assertReason(() -> service.drop(player, entry.id(), 11));

        InventoryEntry equipped = player.inventory().add(container.get(ItemService.class).create(39), 1, 0);
        assertReason(() -> service.drop(player, equipped.id(), 1));

        assertEquals(10, entry.quantity());
        assertTrue(service.items(map).isEmpty());
    }

    @Test
    void pickUp() throws Exception {
        GroundItem item = service.drop(player, entry.id(), 10);
        ExplorationPlayer other = makeOtherExplorationPlayer();
        requestStack.clear();

        assertSame(item, service.pickUp(other, item.cell()));

        assertNull(service.get(item.cell()));
        assertTrue(service.items(map).isEmpty());
        assertEquals(10, other.inventory().stream().filter(e -> e.item().equals(item.item())).findFirst().get().quantity());

        requestStack.assertLast(GroundItems.remove(item.cell().id()));
    }

    @Test
    void pickUpWithoutItem() {
        requestStack.clear();

        assertNull(service.pickUp(player, player.cell()));
        requestStack.assertEmpty();
    }

    @Test
    void expire() {
        GroundItem item = service.drop(player, entry.id(), 3);
        requestStack.clear();

        service.expire(item);

        assertNull(service.get(item.cell()));
        requestStack.assertLast(GroundItems.remove(item.cell().id()));
    }

    @Test
    void expireAfterPickUpShouldBeIgnored() {
        GroundItem item = service.drop(player, entry.id(), 3);
        service.pickUp(player, item.cell());
        GroundItem other = service.drop(player, entry.id(), 1);
        requestStack.clear();

        // Same cell, but another item : the new one must not be removed by the expiration of the first one
        assertEquals(item.cell().id(), other.cell().id());

        service.expire(item);

        assertSame(other, service.get(other.cell()));
        requestStack.assertEmpty();
    }

    @Test
    void expirationIsScheduled() throws Exception {
        setConfigValue("economy.droppedItem.lifetime", "0.1s");
        service = new GroundItemService(container.get(GameConfiguration.class).economy(), container.get(ActivityService.class));

        GroundItem item = service.drop(player, entry.id(), 3);

        assertSame(item, service.get(item.cell()));
        Thread.sleep(500);
        assertNull(service.get(item.cell()));
    }

    private void assertReason(Executable executable) {
        assertEquals(GroundItemException.Reason.NOT_DROPPABLE, assertThrows(GroundItemException.class, executable).reason());
    }
}
