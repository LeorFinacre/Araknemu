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

package fr.quatrevieux.araknemu.game.listener.map.ground;

import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.ground.GroundItem;
import fr.quatrevieux.araknemu.game.exploration.ground.GroundItemService;
import fr.quatrevieux.araknemu.game.exploration.interaction.event.PlayerMoveFinished;
import fr.quatrevieux.araknemu.game.item.ItemService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PickUpGroundItemTest extends GameBaseCase {
    private GroundItemService service;
    private ExplorationPlayer player;
    private PickUpGroundItem listener;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushItemTemplates();
        service = container.get(GroundItemService.class);
        player = explorationPlayer();
        listener = new PickUpGroundItem(service);
    }

    @Test
    void event() {
        assertEquals(PlayerMoveFinished.class, listener.event());
    }

    @Test
    void onMoveFinished() throws Exception {
        GroundItem item = service.drop(player, player.inventory().add(container.get(ItemService.class).create(40), 3).id(), 3);

        listener.on(new PlayerMoveFinished(player, item.cell()));

        assertNull(service.get(item.cell()));
        assertEquals(3, player.inventory().stream().filter(entry -> entry.item().equals(item.item())).findFirst().get().quantity());
    }

    @Test
    void functionalMoveOnTheCellShouldPickUp() throws Exception {
        GroundItem item = service.drop(player, player.inventory().add(container.get(ItemService.class).create(40), 3).id(), 3);

        player.move(item.cell(), fr.arakne.utils.maps.constant.Direction.EAST);

        assertNull(service.get(item.cell()));
    }
}
