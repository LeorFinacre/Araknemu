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

package fr.quatrevieux.araknemu.game.player.inventory.slot.constraint;

import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.item.inventory.exception.TwoHandedWeaponException;
import fr.quatrevieux.araknemu.game.player.inventory.PlayerInventory;
import fr.quatrevieux.araknemu.game.player.inventory.slot.ShieldSlot;
import fr.quatrevieux.araknemu.game.player.inventory.slot.WeaponSlot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TwoHandedWeaponConstraintTest extends GameBaseCase {
    private ItemService service;
    private PlayerInventory inventory;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushItemTemplates().pushWeaponTemplates();
        dataSet.pushItemTemplate(new ItemTemplate(9100, 82, "Bouclier test", 1, Arrays.asList(new ItemTemplateEffectEntry(Effect.ADD_VITALITY, 10, 0, 0, "0d0+10")), 10, "", 0, "", 100));

        service = container.get(ItemService.class);
        inventory = gamePlayer().inventory();
    }

    @Test
    void isTwoHandedWeapon() {
        assertTrue(TwoHandedWeaponConstraint.isTwoHandedWeapon(service.create(89)));
        assertFalse(TwoHandedWeaponConstraint.isTwoHandedWeapon(service.create(40)));
        assertFalse(TwoHandedWeaponConstraint.isTwoHandedWeapon(service.create(9100)));
    }

    @Test
    void shieldWithoutWeapon() {
        assertEquals(ShieldSlot.SLOT_ID, inventory.add(shield(), 1, ShieldSlot.SLOT_ID).position());
    }

    @Test
    void shieldWithOneHandedWeapon() {
        inventory.add(service.create(40), 1, WeaponSlot.SLOT_ID);

        assertEquals(ShieldSlot.SLOT_ID, inventory.add(shield(), 1, ShieldSlot.SLOT_ID).position());
    }

    @Test
    void shieldWithTwoHandedWeapon() {
        inventory.add(service.create(89), 1, WeaponSlot.SLOT_ID);

        assertThrows(TwoHandedWeaponException.class, () -> inventory.add(shield(), 1, ShieldSlot.SLOT_ID));
    }

    @Test
    void twoHandedWeaponWithShield() {
        inventory.add(shield(), 1, ShieldSlot.SLOT_ID);

        assertThrows(TwoHandedWeaponException.class, () -> inventory.add(service.create(89), 1, WeaponSlot.SLOT_ID));
        assertEquals(WeaponSlot.SLOT_ID, inventory.add(service.create(40), 1, WeaponSlot.SLOT_ID).position());
    }

    @Test
    void shieldSlotShouldRefuseOtherItems() {
        assertThrows(Exception.class, () -> inventory.add(service.create(40), 1, ShieldSlot.SLOT_ID));
        assertThrows(Exception.class, () -> inventory.add(service.create(39), 1, ShieldSlot.SLOT_ID));
    }

    private Item shield() {
        return service.create(9100);
    }
}
