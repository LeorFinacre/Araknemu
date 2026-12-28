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

import fr.quatrevieux.araknemu.game.item.inventory.ItemEntry;
import fr.quatrevieux.araknemu.game.item.living.LivingItem;
import fr.quatrevieux.araknemu.game.world.creature.accessory.Accessory;
import fr.quatrevieux.araknemu.game.world.creature.accessory.AccessoryType;

import java.util.Optional;

/**
 * Adapt inventory entry to accessory
 */
public final class InventoryAccessory implements Accessory {
    private final ItemEntry entry;

    public InventoryAccessory(ItemEntry entry) {
        this.entry = entry;
    }

    @Override
    public AccessoryType type() {
        return AccessoryType.bySlot(entry.position());
    }

    @Override
    public int appearance() {
        return entry.templateId();
    }

    /**
     * The skin of the living item associated to the accessory, from 0
     * Zero if there is no living item
     */
    @Override
    public int frame() {
        return living().map(living -> living.skin() - 1).orElse(0);
    }

    /**
     * Format the accessory
     * With an associated living item : the template of the living item, the item type of the host, and the skin, separated by "~"
     */
    @Override
    public String toString() {
        return living()
            .map(living -> Integer.toHexString(living.template()) + "~" + living.type() + "~" + living.skin())
            .orElseGet(() -> Integer.toHexString(appearance()))
        ;
    }

    private Optional<LivingItem> living() {
        return LivingItem.parse(entry.templateId(), -1, entry.effects())
            .filter(living -> living.template() > 0)
        ;
    }
}
