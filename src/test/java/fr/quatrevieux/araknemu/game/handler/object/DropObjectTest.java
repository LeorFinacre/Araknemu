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

package fr.quatrevieux.araknemu.game.handler.object;

import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.ground.GroundItemService;
import fr.quatrevieux.araknemu.game.exploration.interaction.guild.GuildCreationDialog;
import fr.quatrevieux.araknemu.game.guild.GuildService;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.network.game.in.object.ObjectDropRequest;
import fr.quatrevieux.araknemu.network.game.out.game.GroundItems;
import fr.quatrevieux.araknemu.network.game.out.object.DropItemError;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DropObjectTest extends GameBaseCase {
    private GroundItemService service;
    private ExplorationPlayer player;
    private InventoryEntry entry;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushItemTemplates();
        service = container.get(GroundItemService.class);
        player = explorationPlayer();
        entry = player.inventory().add(container.get(ItemService.class).create(40), 10);
        requestStack.clear();
    }

    @Test
    void success() throws Exception {
        handlePacket(new ObjectDropRequest(entry.id(), 4));

        assertEquals(6, entry.quantity());
        assertEquals(1, service.items(player.map()).size());
        requestStack.assertLast(GroundItems.add(service.items(player.map()).iterator().next()));
    }

    @Test
    void cantDrop() throws Exception {
        handlePacket(new ObjectDropRequest(404, 1));

        requestStack.assertLast(DropItemError.cantDrop());
    }

    @Test
    void busy() throws Exception {
        player.interactions().start(new GuildCreationDialog(player, container.get(GuildService.class)));
        requestStack.clear();

        handlePacket(new ObjectDropRequest(entry.id(), 1));

        requestStack.assertLast(DropItemError.cantDrop());
        assertEquals(10, entry.quantity());
        assertTrue(service.items(player.map()).isEmpty());
    }

    @Test
    void noFreeCell() throws Exception {
        entry.add(100);

        for (int i = 0; i < 100; ++i) {
            handlePacket(new ObjectDropRequest(entry.id(), 1));
        }

        requestStack.assertLast(DropItemError.noFreeCell());
    }
}
