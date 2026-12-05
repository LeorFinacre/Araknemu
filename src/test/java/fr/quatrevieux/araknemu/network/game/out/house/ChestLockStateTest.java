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

package fr.quatrevieux.araknemu.network.game.out.house;

import fr.quatrevieux.araknemu.data.living.entity.account.HouseChestStorage;
import fr.quatrevieux.araknemu.data.living.entity.account.HouseOwner;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.data.world.entity.environment.House;
import fr.quatrevieux.araknemu.data.world.entity.environment.HouseChest;
import fr.quatrevieux.araknemu.game.exploration.house.GameHouse;
import fr.quatrevieux.araknemu.game.exploration.house.chest.GameChest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ChestLockStateTest {
    @Test
    void generate() {
        GameHouse house = new GameHouse(new House(66, new Position[] {new Position(10300, 194)}, new Position(10340, 200), 1000), new HouseOwner(66, 1, 1, 0, ""), "bob");

        assertEquals("sX10340_150|0", new ChestLockState(new GameChest(new HouseChest(1, 66, new Position(10340, 150)), house, new HouseChestStorage(1, 1, 0, ""))).toString());
        assertEquals("sX10340_160|1", new ChestLockState(new GameChest(new HouseChest(2, 66, new Position(10340, 160)), house, new HouseChestStorage(2, 1, 0, "1234____"))).toString());
    }
}
