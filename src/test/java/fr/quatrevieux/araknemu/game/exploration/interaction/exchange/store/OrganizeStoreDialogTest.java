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

package fr.quatrevieux.araknemu.game.exploration.interaction.exchange.store;

import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.exchange.ExchangeType;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.game.player.store.PlayerStore;
import fr.quatrevieux.araknemu.game.player.store.PlayerStoreEntry;
import fr.quatrevieux.araknemu.game.player.store.PlayerStoreService;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeCreated;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeLeaved;
import fr.quatrevieux.araknemu.network.game.out.exchange.store.PlayerStoreItemMovement;
import fr.quatrevieux.araknemu.network.game.out.exchange.store.PlayerStoreList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrganizeStoreDialogTest extends GameBaseCase {
    private ExplorationPlayer player;
    private PlayerStore store;
    private OrganizeStoreDialog dialog;
    private InventoryEntry entry;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushItemTemplates();
        player = explorationPlayer();
        store = container.get(PlayerStoreService.class).load(player.id());
        entry = player.inventory().add(container.get(ItemService.class).create(40), 10);
        dialog = new OrganizeStoreDialog(player, store);
        player.interactions().start(dialog);
        requestStack.clear();
    }

    @Test
    void start() {
        store.add(container.get(ItemService.class).create(39), 1, 50);
        requestStack.clear();

        player.interactions().remove();
        player.interactions().start(dialog);

        requestStack.assertAll(
            new ExchangeCreated(ExchangeType.PLAYER_STORE_SELL),
            new PlayerStoreList(store.entries())
        );
        assertSame(store, dialog.store());
    }

    @Test
    void leave() {
        dialog.leave();

        assertFalse(player.interactions().interacting());
        requestStack.assertLast(ExchangeLeaved.accepted());
    }

    @Test
    void stop() {
        player.interactions().stop();

        assertFalse(player.interactions().interacting());
        requestStack.assertLast(ExchangeLeaved.accepted());
    }

    @Test
    void putOnSale() {
        dialog.item(entry.id(), 4, 150);

        PlayerStoreEntry storeEntry = store.get(1);

        assertEquals(6, entry.quantity());
        assertEquals(4, storeEntry.quantity());
        assertEquals(150, storeEntry.price());
        assertEquals(entry.item(), storeEntry.item());
        requestStack.assertLast(PlayerStoreItemMovement.updated(storeEntry));
    }

    @Test
    void putOnSaleMoreThanAvailableShouldMoveAll() {
        dialog.item(entry.id(), 20, 150);

        assertEquals(10, store.get(1).quantity());
        assertFalse(player.inventory().stream().anyMatch(other -> other.id() == entry.id()));
    }

    @Test
    void putOnSaleErrors() {
        dialog.item(404, 1, 150);
        dialog.item(entry.id(), 1, 0);

        InventoryEntry equipped = player.inventory().add(container.get(ItemService.class).create(39), 1, 0);
        requestStack.clear();
        dialog.item(equipped.id(), 1, 150);

        assertTrue(store.isEmpty());
        assertEquals(10, entry.quantity());
        requestStack.assertEmpty();
    }

    @Test
    void takeBackPartial() {
        dialog.item(entry.id(), 10, 150);
        requestStack.clear();

        dialog.item(1, -4, 0);

        assertEquals(6, store.get(1).quantity());
        assertEquals(4, player.inventory().stream().filter(other -> other.templateId() == 40).findFirst().get().quantity());
        requestStack.assertLast(PlayerStoreItemMovement.updated(store.get(1)));
    }

    @Test
    void takeBackAll() {
        dialog.item(entry.id(), 10, 150);
        requestStack.clear();

        dialog.item(1, -20, 0);

        assertNull(store.get(1));
        assertEquals(10, player.inventory().stream().filter(other -> other.templateId() == 40).findFirst().get().quantity());
        requestStack.assertLast(PlayerStoreItemMovement.removed(1));
    }

    @Test
    void takeBackNotFound() {
        dialog.item(404, -1, 0);

        requestStack.assertEmpty();
    }

    @Test
    void changePrice() {
        dialog.item(entry.id(), 10, 150);
        requestStack.clear();

        dialog.item(1, 0, 75);

        assertEquals(75, store.get(1).price());
        requestStack.assertLast(PlayerStoreItemMovement.updated(store.get(1)));
    }

    @Test
    void changePriceErrors() {
        dialog.item(entry.id(), 10, 150);
        requestStack.clear();

        dialog.item(1, 0, 0);
        dialog.item(404, 0, 10);

        assertEquals(150, store.get(1).price());
        requestStack.assertEmpty();
    }
}
