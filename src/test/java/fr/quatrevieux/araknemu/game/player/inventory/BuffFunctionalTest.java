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

package fr.quatrevieux.araknemu.game.player.inventory;

import fr.quatrevieux.araknemu.data.constant.Characteristic;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.item.inventory.exception.InventoryException;
import fr.quatrevieux.araknemu.game.item.inventory.exception.ItemNotFoundException;
import fr.quatrevieux.araknemu.game.item.type.BuffItem;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.inventory.event.BuffChanged;
import fr.quatrevieux.araknemu.game.player.inventory.slot.BuffSlot;
import fr.quatrevieux.araknemu.network.game.out.account.Stats;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BuffFunctionalTest extends GameBaseCase {
    private GamePlayer player;
    private PlayerInventory inventory;
    private ItemService service;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushItemTemplates().pushBuffItems();

        player = gamePlayer(true);
        inventory = player.inventory();
        service = container.get(ItemService.class);
    }

    @Test
    void createBuffItems() {
        BuffItem candy = (BuffItem) service.create(9630);
        BuffItem blessing = (BuffItem) service.create(1724);
        BuffItem curse = (BuffItem) service.create(1725);
        BuffItem eternal = (BuffItem) service.create(7399);

        assertEquals(30, candy.remainingFights().getAsInt());
        assertEquals(5, blessing.remainingFights().getAsInt());
        assertEquals(1, curse.remainingFights().getAsInt());
        assertFalse(eternal.remainingFights().isPresent());
        assertEquals(1, candy.characteristics().size());
        assertEquals(Characteristic.AGILITY, candy.characteristics().get(0).characteristic());
    }

    @Test
    void placeCandy() {
        InventoryEntry entry = inventory.add(service.create(9630), 3);
        AtomicReference<BuffChanged> ref = new AtomicReference<>();
        player.dispatcher().add(BuffChanged.class, ref::set);
        requestStack.clear();

        assertTrue(inventory.placeBuff(entry));

        InventoryEntry placed = inventory.bySlot(BuffSlot.BOOST).get();

        assertEquals(2, entry.quantity());
        assertEquals(1, placed.quantity());
        assertEquals(9630, placed.templateId());
        assertEquals(BuffSlot.BOOST, ref.get().slot());
        assertTrue(ref.get().added());
        assertEquals(1, inventory.buffs().size());

        assertEquals(50, player.properties().characteristics().boost().get(Characteristic.AGILITY));
        assertEquals(0, player.properties().characteristics().stuff().get(Characteristic.AGILITY));
        assertEquals(
            player.properties().characteristics().base().get(Characteristic.AGILITY) + 50,
            player.properties().characteristics().get(Characteristic.AGILITY)
        );
        requestStack.assertOne(new Stats(player.properties()));
    }

    @Test
    void placeCandyShouldReplaceTheCurrentOne() {
        InventoryEntry first = inventory.add(service.create(9630));
        InventoryEntry second = inventory.add(service.create(9634));

        assertTrue(inventory.placeBuff(first));
        assertTrue(inventory.placeBuff(second));

        assertThrows(ItemNotFoundException.class, () -> inventory.get(first.id()));
        assertSame(second, inventory.bySlot(BuffSlot.BOOST).get());
        assertEquals(0, player.properties().characteristics().boost().get(Characteristic.AGILITY));
        assertEquals(100, player.properties().characteristics().boost().get(Characteristic.WISDOM));
    }

    @Test
    void placeBlessingsUseTheTwoSlotsThenReplaceTheFirst() {
        InventoryEntry courage = inventory.add(service.create(1724));
        InventoryEntry aubaine = inventory.add(service.create(2206));
        InventoryEntry souplesse = inventory.add(service.create(1982));

        assertTrue(inventory.placeBuff(courage));
        assertTrue(inventory.placeBuff(aubaine));

        assertEquals(22, courage.position());
        assertEquals(23, aubaine.position());
        assertEquals(25, player.properties().characteristics().boost().get(Characteristic.STRENGTH));
        assertEquals(25, player.properties().characteristics().boost().get(Characteristic.LUCK));

        assertTrue(inventory.placeBuff(souplesse));

        assertThrows(ItemNotFoundException.class, () -> inventory.get(courage.id()));
        assertEquals(22, souplesse.position());
        assertEquals(23, aubaine.position());
        assertEquals(0, player.properties().characteristics().boost().get(Characteristic.STRENGTH));
        assertEquals(25, player.properties().characteristics().boost().get(Characteristic.AGILITY));
    }

    @Test
    void placeCurse() {
        InventoryEntry curse = inventory.add(service.create(1725));

        assertTrue(inventory.placeBuff(curse));

        assertEquals(24, curse.position());
        assertEquals(-25, player.properties().characteristics().boost().get(Characteristic.STRENGTH));
    }

    @Test
    void placeBuffNotABuffItem() {
        InventoryEntry entry = inventory.add(service.create(284));

        assertFalse(inventory.placeBuff(entry));
        assertEquals(-1, entry.position());
    }

    @Test
    void placeBuffAlreadyPlaced() {
        InventoryEntry entry = inventory.add(service.create(9630));

        assertTrue(inventory.placeBuff(entry));
        assertFalse(inventory.placeBuff(entry));
        assertEquals(BuffSlot.BOOST, entry.position());
    }

    @Test
    void buffItemCannotBeMovedOnAnotherSlotType() {
        InventoryEntry entry = inventory.add(service.create(9630));

        assertThrows(InventoryException.class, () -> entry.move(22, 1));
        assertThrows(InventoryException.class, () -> entry.move(0, 1));
    }

    @Test
    void removeBuffShouldUpdateBoost() {
        InventoryEntry entry = inventory.add(service.create(9630));
        inventory.placeBuff(entry);

        entry.unequip();

        assertEquals(-1, entry.position());
        assertEquals(0, player.properties().characteristics().boost().get(Characteristic.AGILITY));
        assertEquals(0, inventory.buffs().size());
    }

    @Test
    void deleteBuffShouldUpdateBoost() {
        InventoryEntry entry = inventory.add(service.create(9630));
        inventory.placeBuff(entry);

        inventory.delete(entry.id());

        assertEquals(0, player.properties().characteristics().boost().get(Characteristic.AGILITY));
    }

    @Test
    void boostShouldBeLoadedWithThePlayer() throws Exception {
        InventoryEntry entry = inventory.add(service.create(9630));
        inventory.placeBuff(entry);

        assertEquals(BuffSlot.BOOST, dataSet.refresh(entry.entity()).position());
    }
}
