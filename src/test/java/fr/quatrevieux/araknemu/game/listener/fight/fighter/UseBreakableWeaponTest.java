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
import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate;
import fr.quatrevieux.araknemu.game.fight.FightBaseCase;
import fr.quatrevieux.araknemu.game.fight.ending.reward.FightReward;
import fr.quatrevieux.araknemu.game.fight.event.FightFinished;
import fr.quatrevieux.araknemu.game.fight.event.FightLeaved;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.item.effect.SpecialEffect;
import fr.quatrevieux.araknemu.game.item.inventory.exception.ItemNotFoundException;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.game.player.inventory.slot.WeaponSlot;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UseBreakableWeaponTest extends FightBaseCase {
    private DefaultListenerAggregate listener;
    private ItemService service;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushItemTemplates();
        dataSet.pushItemTemplate(new ItemTemplate(9001, 6, "Epée éthérée", 1, Arrays.asList(
            new ItemTemplateEffectEntry(Effect.INFLICT_DAMAGE_NEUTRAL, 1, 7, 0, "1d7+0"),
            new ItemTemplateEffectEntry(Effect.BREAKABLE_ITEM_POINTS, 3, 0, 0, "0d0+3")
        ), 20, "", 0, "4;1;1;50;30;5;0", 200));

        createFight();

        service = container.get(ItemService.class);
        listener = new DefaultListenerAggregate();
        listener.register(new UseBreakableWeapon(player.fighter(), service));
        requestStack.clear();
    }

    @Test
    void withoutWeapon() {
        listener.dispatch(new FightFinished(Mockito.mock(FightReward.class)));

        requestStack.assertEmpty();
    }

    @Test
    void notBreakableWeapon() {
        InventoryEntry entry = player.inventory().add(service.create(40), 1, WeaponSlot.SLOT_ID);
        requestStack.clear();

        listener.dispatch(new FightFinished(Mockito.mock(FightReward.class)));

        assertEquals(service.create(40), entry.item());
        requestStack.assertEmpty();
    }

    @Test
    void notEquippedBreakableWeapon() {
        InventoryEntry entry = player.inventory().add(service.create(9001));

        listener.dispatch(new FightFinished(Mockito.mock(FightReward.class)));

        assertArrayEquals(new int[] {3, 3, 3}, durability(entry).arguments());
    }

    @Test
    void onFightFinishedShouldDecreaseDurability() {
        InventoryEntry entry = player.inventory().add(service.create(9001), 1, WeaponSlot.SLOT_ID);

        assertArrayEquals(new int[] {3, 3, 3}, durability(entry).arguments());

        listener.dispatch(new FightFinished(Mockito.mock(FightReward.class)));

        assertArrayEquals(new int[] {3, 2, 3}, durability(entry).arguments());
        assertEquals(WeaponSlot.SLOT_ID, entry.position());
        assertEquals(2, entry.effects().size());
        assertEquals(Effect.INFLICT_DAMAGE_NEUTRAL, entry.effects().get(0).effect());
        assertEquals(7, entry.effects().get(0).max());
        assertEquals(Effect.BREAKABLE_ITEM_POINTS, entry.effects().get(1).effect());
        assertEquals(2, entry.effects().get(1).max());
        assertEquals(3, entry.effects().get(1).special());
    }

    @Test
    void onFightLeavedWithRewardShouldDecreaseDurability() {
        InventoryEntry entry = player.inventory().add(service.create(9001), 1, WeaponSlot.SLOT_ID);

        listener.dispatch(new FightLeaved(Mockito.mock(FightReward.class)));

        assertArrayEquals(new int[] {3, 2, 3}, durability(entry).arguments());
    }

    @Test
    void onFightLeavedWithoutRewardShouldNotChangeDurability() {
        InventoryEntry entry = player.inventory().add(service.create(9001), 1, WeaponSlot.SLOT_ID);

        listener.dispatch(new FightLeaved());

        assertArrayEquals(new int[] {3, 3, 3}, durability(entry).arguments());
    }

    @Test
    void shouldBeDestroyedWhenDurabilityReachZero() {
        InventoryEntry entry = player.inventory().add(service.create(9001), 1, WeaponSlot.SLOT_ID);

        listener.dispatch(new FightFinished(Mockito.mock(FightReward.class)));
        listener.dispatch(new FightFinished(Mockito.mock(FightReward.class)));
        assertTrue(player.inventory().bySlot(WeaponSlot.SLOT_ID).isPresent());

        listener.dispatch(new FightFinished(Mockito.mock(FightReward.class)));

        assertFalse(player.inventory().bySlot(WeaponSlot.SLOT_ID).isPresent());
        assertThrows(ItemNotFoundException.class, () -> player.inventory().get(entry.id()));
        requestStack.assertLast(Error.etherealWeaponBroken());
    }

    private SpecialEffect durability(InventoryEntry entry) {
        return entry.item().specials().stream()
            .filter(effect -> effect.effect() == Effect.BREAKABLE_ITEM_POINTS)
            .findFirst()
            .get()
        ;
    }
}
