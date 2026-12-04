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
import fr.quatrevieux.araknemu.game.exploration.ground.event.GroundItemRemoved;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.network.game.out.game.GroundItems;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SendGroundItemRemovedTest extends GameBaseCase {
    @Test
    void on() throws Exception {
        dataSet.pushItemTemplates();
        ExplorationPlayer player = explorationPlayer();
        SendGroundItemRemoved listener = new SendGroundItemRemoved(player.map());
        GroundItem item = new GroundItem(container.get(ItemService.class).create(40), 2, player.map().get(150));
        requestStack.clear();

        assertEquals(GroundItemRemoved.class, listener.event());

        listener.on(new GroundItemRemoved(item));

        requestStack.assertLast(GroundItems.remove(150));
    }
}
