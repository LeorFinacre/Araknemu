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

package fr.quatrevieux.araknemu.game.listener.fight.fighter;

import fr.quatrevieux.araknemu.core.event.DefaultListenerAggregate;
import fr.quatrevieux.araknemu.data.constant.Characteristic;
import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.game.fight.FightBaseCase;
import fr.quatrevieux.araknemu.game.fight.ending.reward.FightReward;
import fr.quatrevieux.araknemu.game.fight.event.FightFinished;
import fr.quatrevieux.araknemu.game.fight.event.FightLeaved;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.item.inventory.exception.ItemNotFoundException;
import fr.quatrevieux.araknemu.game.item.type.BuffItem;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.game.player.inventory.slot.BuffSlot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UseBuffItemsTest extends FightBaseCase {
    private DefaultListenerAggregate listener;
    private ItemService service;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushItemTemplates().pushBuffItems();

        createFight();

        service = container.get(ItemService.class);
        listener = new DefaultListenerAggregate();
        listener.register(new UseBuffItems(player.fighter(), service));
        requestStack.clear();
    }

    @Test
    void withoutBuff() {
        listener.dispatch(new FightFinished(Mockito.mock(FightReward.class)));

        requestStack.assertEmpty();
    }

    @Test
    void notPlacedBuffShouldNotBeUsed() {
        InventoryEntry entry = player.inventory().add(service.create(9630));

        listener.dispatch(new FightFinished(Mockito.mock(FightReward.class)));

        assertEquals(30, remaining(entry));
    }

    @Test
    void onFightFinishedShouldDecreaseRemainingFights() {
        InventoryEntry candy = place(9630);
        InventoryEntry blessing = place(1724);

        listener.dispatch(new FightFinished(Mockito.mock(FightReward.class)));

        assertEquals(29, remaining(candy));
        assertEquals(4, remaining(blessing));
        assertEquals(BuffSlot.BOOST, candy.position());
        assertEquals(22, blessing.position());
        assertEquals(2, candy.effects().size());
        assertEquals(Effect.ADD_AGILITY, candy.effects().get(0).effect());
        assertEquals(Effect.REMAINING_TURNS, candy.effects().get(1).effect());
        assertEquals(29, candy.effects().get(1).min());
        assertEquals(50, player.properties().characteristics().boost().get(Characteristic.AGILITY));
    }

    @Test
    void onFightLeavedWithRewardShouldDecreaseRemainingFights() {
        InventoryEntry candy = place(9630);

        listener.dispatch(new FightLeaved(Mockito.mock(FightReward.class)));

        assertEquals(29, remaining(candy));
    }

    @Test
    void onFightLeavedWithoutRewardShouldNotChange() {
        InventoryEntry candy = place(9630);

        listener.dispatch(new FightLeaved());

        assertEquals(30, remaining(candy));
    }

    @Test
    void shouldBeDestroyedWhenNoFightRemains() {
        InventoryEntry curse = place(1725);

        assertEquals(-25, player.properties().characteristics().boost().get(Characteristic.STRENGTH));

        listener.dispatch(new FightFinished(Mockito.mock(FightReward.class)));

        assertFalse(player.inventory().bySlot(24).isPresent());
        assertThrows(ItemNotFoundException.class, () -> player.inventory().get(curse.id()));
        assertEquals(0, player.properties().characteristics().boost().get(Characteristic.STRENGTH));
    }

    @Test
    void withoutRemainingFightsShouldNeverExpire() {
        InventoryEntry eternal = place(7399);

        listener.dispatch(new FightFinished(Mockito.mock(FightReward.class)));

        assertTrue(player.inventory().bySlot(22).isPresent());
        assertEquals(7399, eternal.templateId());
    }

    private InventoryEntry place(int templateId) {
        InventoryEntry entry = player.inventory().add(service.create(templateId));
        player.inventory().placeBuff(entry);

        return entry;
    }

    private int remaining(InventoryEntry entry) {
        return ((BuffItem) entry.item()).remainingFights().getAsInt();
    }
}
