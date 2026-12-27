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

package fr.quatrevieux.araknemu.game.player.sprite;

import fr.quatrevieux.araknemu.game.world.creature.accessory.AbstractAccessories;
import fr.quatrevieux.araknemu.game.world.creature.accessory.Accessories;
import fr.quatrevieux.araknemu.game.world.creature.accessory.Accessory;
import fr.quatrevieux.araknemu.game.world.creature.accessory.AccessoryType;
import fr.quatrevieux.araknemu.game.world.creature.accessory.NullAccessory;

import java.util.function.BooleanSupplier;

/**
 * Accessories of a player which can ride a mount
 * The pet cannot follow its master on a mount : it's hidden while the player rides
 */
public final class RidingAccessories extends AbstractAccessories {
    private final Accessories accessories;
    private final BooleanSupplier riding;

    /**
     * @param accessories The accessories of the inventory
     * @param riding Check if the player rides its mount
     */
    public RidingAccessories(Accessories accessories, BooleanSupplier riding) {
        this.accessories = accessories;
        this.riding = riding;
    }

    @Override
    public Accessory get(AccessoryType type) {
        if (type == AccessoryType.PET && riding.getAsBoolean()) {
            return NullAccessory.from(type);
        }

        return accessories.get(type);
    }
}
