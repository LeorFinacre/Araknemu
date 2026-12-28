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
package fr.quatrevieux.araknemu.game.player.inventory.accessory;

import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.game.world.creature.accessory.AccessoryType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InventoryAccessoryTest extends GameBaseCase {
    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushItemTemplates().pushItemSets();
    }

    @Test
    void data() throws Exception {
        InventoryEntry entry = gamePlayer().inventory().add(container.get(ItemService.class).create(2411), 1, 6);
        InventoryAccessory accessory = new InventoryAccessory(entry);

        assertEquals(AccessoryType.HELMET, accessory.type());
        assertEquals(2411, accessory.appearance());
        assertEquals(-1, accessory.itemType());
        assertEquals(0, accessory.frame());
        assertEquals("96b", accessory.toString());
    }

    @Test
    void withLivingItem() throws Exception {
        InventoryEntry entry = gamePlayer().inventory().add(container.get(ItemService.class).retrieve(2411, Arrays.asList(
            new ItemTemplateEffectEntry(Effect.LIVING_ITEM_TEMPLATE, 0, 0, 9234, ""),
            new ItemTemplateEffectEntry(Effect.LIVING_ITEM_SKIN, 0, 0, 3, ""),
            new ItemTemplateEffectEntry(Effect.LIVING_ITEM_TYPE, 0, 0, 16, "")
        )), 1, 6);
        InventoryAccessory accessory = new InventoryAccessory(entry);

        assertEquals(2411, accessory.appearance());
        assertEquals(2, accessory.frame());
        assertEquals("2412~16~3", accessory.toString());
    }
}
