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

package fr.quatrevieux.araknemu.network.game.out.game;

import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.ground.GroundItem;
import fr.quatrevieux.araknemu.game.item.ItemService;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GroundItemsTest extends GameBaseCase {
    @Test
    void add() throws Exception {
        dataSet.pushItemTemplates();
        ExplorationPlayer player = explorationPlayer();
        ItemService itemService = container.get(ItemService.class);

        GroundItem first = new GroundItem(itemService.create(40), 2, player.map().get(150));
        GroundItem second = new GroundItem(itemService.create(39), 1, player.map().get(152));

        assertEquals("GDO+150;40;0", GroundItems.add(first).toString());
        assertEquals("GDO+150;40;0|152;39;0", GroundItems.add(Arrays.asList(first, second)).toString());
    }

    @Test
    void remove() {
        assertEquals("GDO-150", GroundItems.remove(150).toString());
    }
}
