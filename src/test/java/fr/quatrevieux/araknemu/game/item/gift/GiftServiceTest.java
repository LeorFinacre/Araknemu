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

package fr.quatrevieux.araknemu.game.item.gift;

import fr.quatrevieux.araknemu.data.world.repository.item.ItemGiftRepository;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GiftServiceTest extends GameBaseCase {
    private GiftService service;
    private Random random;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushItemTemplates();
        dataSet.pushItemGift(8335, 39, 1);
        dataSet.pushItemGift(8335, 40, 3);

        random = Mockito.mock(Random.class);
        service = new GiftService(container.get(ItemGiftRepository.class), container.get(ItemService.class), random);

        gamePlayer(true);
        explorationPlayer();
        requestStack.clear();
    }

    @Test
    void isGift() {
        assertTrue(service.isGift(8335));
        assertFalse(service.isGift(8336));
        assertFalse(service.isGift(39));
    }

    @Test
    void openShouldDrawByWeight() throws Exception {
        Mockito.when(random.nextInt(4)).thenReturn(0);
        assertEquals(39, service.open(explorationPlayer(), 8335));
        requestStack.assertLast(Information.itemObtained(1, 39));

        Mockito.when(random.nextInt(4)).thenReturn(1);
        assertEquals(40, service.open(explorationPlayer(), 8335));

        Mockito.when(random.nextInt(4)).thenReturn(3);
        assertEquals(40, service.open(explorationPlayer(), 8335));
        requestStack.assertLast(Information.itemObtained(1, 40));

        assertEquals(1, count(39));
        assertEquals(2, count(40));
    }

    @Test
    void openNotAGift() throws Exception {
        assertEquals(-1, service.open(explorationPlayer(), 8336));
        requestStack.assertEmpty();
    }

    private int count(int templateId) throws Exception {
        return explorationPlayer().inventory().stream().filter(entry -> entry.templateId() == templateId).mapToInt(InventoryEntry::quantity).sum();
    }
}
