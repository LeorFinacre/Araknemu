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
 * Copyright (c) 2017-2019 Vincent Quatrevieux
 */

package fr.quatrevieux.araknemu.game.handler.exchange.movement;

import fr.quatrevieux.araknemu.core.network.exception.CloseImmediately;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.exchange.player.PlayerExchangeParty;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.network.game.in.exchange.movement.ItemsMovement;
import fr.quatrevieux.araknemu.network.game.out.exchange.movement.local.LocalExchangeObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SetExchangeItemsTest extends GameBaseCase {
    private ExplorationPlayer player;
    private ExplorationPlayer other;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        player = explorationPlayer();
        other = makeOtherExplorationPlayer();

        other.changeMap(player.map(), 123);

        for (PlayerExchangeParty party : PlayerExchangeParty.make(player, other)) {
            party.start();
        }

        dataSet.pushItemTemplates().pushItemSets();
    }

    @Test
    void success() throws Exception {
        InventoryEntry entry = player.inventory().add(container.get(ItemService.class).create(2422));

        handlePacket(new ItemsMovement(entry.id(), 1, 0));

        requestStack.assertLast(new LocalExchangeObject(entry, 1));
    }

    @Test
    void notExploring() {
        session.setExploration(null);

        assertThrows(CloseImmediately.class, () -> handlePacket(new ItemsMovement(0, 1, 0)));
    }

    @Test
    void zeroQuantityShouldBeIgnoredOnExchange() throws Exception {
        InventoryEntry entry = player.inventory().add(container.get(ItemService.class).create(39));
        requestStack.clear();

        handlePacket(new ItemsMovement(entry.id(), 0, 0));

        requestStack.assertEmpty();
    }

    @Test
    void organizeStore() throws Exception {
        player.interactions().stop();
        InventoryEntry entry = player.inventory().add(container.get(ItemService.class).create(40), 5);
        fr.quatrevieux.araknemu.game.player.store.PlayerStore store = container.get(fr.quatrevieux.araknemu.game.player.store.PlayerStoreService.class).load(player.id());
        player.interactions().start(new fr.quatrevieux.araknemu.game.exploration.interaction.exchange.store.OrganizeStoreDialog(player, store));
        requestStack.clear();

        handlePacket(new ItemsMovement(entry.id(), 2, 150));
        assertEquals(2, store.get(1).quantity());
        assertEquals(150, store.get(1).price());
        assertEquals(3, entry.quantity());

        handlePacket(new ItemsMovement(1, 0, 300));
        assertEquals(300, store.get(1).price());

        handlePacket(new ItemsMovement(1, -2, 0));
        assertTrue(store.isEmpty());
    }
}
