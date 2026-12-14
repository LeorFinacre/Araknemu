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

import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.item.SuperType;
import fr.quatrevieux.araknemu.game.item.inventory.exception.InventoryException;
import fr.quatrevieux.araknemu.game.item.inventory.exception.TwoHandedWeaponException;
import fr.quatrevieux.araknemu.game.item.type.Weapon;
import fr.quatrevieux.araknemu.game.player.inventory.slot.InventorySlots;
import fr.quatrevieux.araknemu.game.player.inventory.slot.ShieldSlot;
import fr.quatrevieux.araknemu.game.player.inventory.slot.WeaponSlot;

/**
 * A two-handed weapon and a shield cannot be equipped together
 * This constraint is used on the weapon slot and on the shield slot
 */
public final class TwoHandedWeaponConstraint implements SlotConstraint {
    private final InventorySlots inventorySlots;

    public TwoHandedWeaponConstraint(InventorySlots inventorySlots) {
        this.inventorySlots = inventorySlots;
    }

    @Override
    public void check(Item item, int quantity) throws InventoryException {
        if (isTwoHandedWeapon(item) && inventorySlots.get(ShieldSlot.SLOT_ID).entry().isPresent()) {
            throw new TwoHandedWeaponException();
        }

        if (item.type().superType() == SuperType.SHIELD && inventorySlots.get(WeaponSlot.SLOT_ID).entry().filter(entry -> isTwoHandedWeapon(entry.item())).isPresent()) {
            throw new TwoHandedWeaponException();
        }
    }

    /**
     * Check if the given item is a two-handed weapon
     */
    public static boolean isTwoHandedWeapon(Item item) {
        return item instanceof Weapon && ((Weapon) item).info().isTwoHanded();
    }
}
