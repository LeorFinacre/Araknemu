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

import fr.quatrevieux.araknemu.game.world.creature.accessory.Accessories;
import fr.quatrevieux.araknemu.game.world.creature.accessory.Accessory;
import fr.quatrevieux.araknemu.game.world.creature.accessory.AccessoryType;
import fr.quatrevieux.araknemu.game.world.creature.accessory.NullAccessory;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertSame;

class RidingAccessoriesTest {
    @Test
    void petHiddenWhileRiding() {
        Accessories inventory = Mockito.mock(Accessories.class);
        Accessory pet = Mockito.mock(Accessory.class);
        Accessory helmet = Mockito.mock(Accessory.class);
        Mockito.when(inventory.get(AccessoryType.PET)).thenReturn(pet);
        Mockito.when(inventory.get(AccessoryType.HELMET)).thenReturn(helmet);

        AtomicBoolean riding = new AtomicBoolean(false);
        RidingAccessories accessories = new RidingAccessories(inventory, riding::get);

        assertSame(pet, accessories.get(AccessoryType.PET));
        assertSame(helmet, accessories.get(AccessoryType.HELMET));

        riding.set(true);

        assertSame(NullAccessory.from(AccessoryType.PET), accessories.get(AccessoryType.PET));
        assertSame(helmet, accessories.get(AccessoryType.HELMET));
        assertSame(NullAccessory.from(AccessoryType.PET), accessories.all().get(3));
    }
}
