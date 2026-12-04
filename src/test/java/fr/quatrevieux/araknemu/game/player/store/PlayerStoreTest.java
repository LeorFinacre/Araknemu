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

package fr.quatrevieux.araknemu.game.player.store;

import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.item.inventory.ItemEntry;
import fr.quatrevieux.araknemu.game.item.inventory.exception.InventoryException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerStoreTest extends GameBaseCase {
    private PlayerStoreService service;
    private ItemService itemService;
    private PlayerStore store;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushItemTemplates();
        service = container.get(PlayerStoreService.class);
        itemService = container.get(ItemService.class);
        store = service.load(1);
    }

    @Test
    void emptyStore() {
        assertEquals(1, store.playerId());
        assertTrue(store.isEmpty());
        assertEquals(0, store.size());
        assertEquals(0, store.totalPrice());
        assertTrue(store.entries().isEmpty());
        assertNull(store.get(1));
    }

    @Test
    void add() {
        Item item = itemService.create(39);
        PlayerStoreEntry entry = store.add(item, 2, 150);

        assertEquals(1, entry.id());
        assertSame(item, entry.item());
        assertEquals(2, entry.quantity());
        assertEquals(150, entry.price());
        assertEquals(39, entry.templateId());
        assertEquals(ItemEntry.DEFAULT_POSITION, entry.position());
        assertSame(entry, store.get(1));
        assertFalse(store.isEmpty());
        assertEquals(300, store.totalPrice());

        assertEquals(2, store.add(itemService.create(40), 1, 10).id());
        assertEquals(2, store.size());
        assertEquals(310, store.totalPrice());
    }

    @Test
    void addSameItemShouldMergeAndChangePrice() {
        Item item = itemService.create(40);
        PlayerStoreEntry entry = store.add(item, 2, 150);

        assertSame(entry, store.add(itemService.create(40), 3, 200));
        assertEquals(5, entry.quantity());
        assertEquals(200, entry.price());
        assertEquals(1, store.size());
    }

    @Test
    void setPrice() {
        PlayerStoreEntry entry = store.add(itemService.create(39), 2, 150);

        store.setPrice(entry, 75);

        assertEquals(75, entry.price());
        assertEquals(75, service.load(1).get(entry.id()).price());
    }

    @Test
    void entryAddAndRemove() {
        PlayerStoreEntry entry = store.add(itemService.create(40), 5, 10);

        entry.add(2);
        assertEquals(7, entry.quantity());

        entry.remove(3);
        assertEquals(4, entry.quantity());
        assertEquals(4, service.load(1).get(entry.id()).quantity());

        entry.remove(4);
        assertTrue(store.isEmpty());
        assertTrue(service.load(1).isEmpty());
    }

    @Test
    void entryInvalidQuantity() {
        PlayerStoreEntry entry = store.add(itemService.create(40), 5, 10);

        assertThrows(InventoryException.class, () -> entry.add(0));
        assertThrows(InventoryException.class, () -> entry.remove(0));
        assertThrows(InventoryException.class, () -> entry.remove(6));
        assertEquals(5, entry.quantity());
    }

    @Test
    void loadShouldRestoreItems() {
        Item item = itemService.create(39);
        store.add(item, 2, 150);
        store.add(itemService.create(40), 3, 10);

        PlayerStore loaded = service.load(1);

        assertEquals(2, loaded.size());
        assertEquals(item, loaded.get(1).item());
        assertEquals(150, loaded.get(1).price());
        assertEquals(3, loaded.get(2).quantity());
        assertEquals(330, loaded.totalPrice());
        assertTrue(service.load(2).isEmpty());
    }
}
