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

package fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.object;

import fr.quatrevieux.araknemu.data.world.entity.environment.npc.ResponseAction;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.Action;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import org.junit.jupiter.api.BeforeEach;
import fr.quatrevieux.araknemu.network.game.out.info.ItemInformation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AddObjectTest extends GameBaseCase {
    private AddObject.Factory factory;
    private ExplorationPlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushItemTemplates().pushItemSets();

        player = explorationPlayer();
        factory = new AddObject.Factory(container.get(ItemService.class));
    }

    @Test
    void factory() {
        assertEquals("ADD_OBJECT", factory.type());
        assertInstanceOf(AddObject.class, factory.create(new ResponseAction(1, "ADD_OBJECT", "2416")));
    }

    @Test
    void apply() {
        Action action = factory.create(new ResponseAction(1, "ADD_OBJECT", "2416"));

        assertTrue(action.check(player));
        action.apply(player);

        InventoryEntry entry = player.inventory().stream().filter(e -> e.item().template().id() == 2416).findFirst().get();
        assertEquals(1, entry.quantity());
    }

    @Test
    void applyWithQuantity() {
        factory.create(new ResponseAction(1, "ADD_OBJECT", "2411,3")).apply(player);

        requestStack.assertLast(ItemInformation.obtained(3, 2411));

        assertEquals(3, player.inventory().stream().filter(e -> e.item().template().id() == 2411).mapToInt(InventoryEntry::quantity).sum());
    }
}
