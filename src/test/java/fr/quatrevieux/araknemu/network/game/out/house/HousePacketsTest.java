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

import fr.quatrevieux.araknemu.data.living.entity.account.HouseOwner;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.data.world.entity.environment.House;
import fr.quatrevieux.araknemu.game.exploration.house.GameHouse;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HousePacketsTest {
    private GameHouse house(HouseOwner owner, String pseudo) {
        return new GameHouse(new House(66, new Position[] {new Position(10300, 194)}, new Position(10340, 200), 1000), owner, pseudo);
    }

    @Test
    void houseProperties() {
        assertEquals("hP66|;1", new HouseProperties(house(null, "")).toString());
        assertEquals("hP66|Bob;0", new HouseProperties(house(new HouseOwner(66, 1, 5, 0, ""), "Bob")).toString());
        assertEquals("hP66|Bob;1", new HouseProperties(house(new HouseOwner(66, 1, 5, 1500, ""), "Bob")).toString());
    }

    @Test
    void houseLockState() {
        assertEquals("hX66|0", new HouseLockState(house(null, "")).toString());
        assertEquals("hX66|0", new HouseLockState(house(new HouseOwner(66, 1, 5, 0, ""), "Bob")).toString());
        assertEquals("hX66|1", new HouseLockState(house(new HouseOwner(66, 1, 5, 0, "1234____"), "Bob")).toString());
    }

    @Test
    void houseList() {
        assertEquals("hL+|66;0;0", HouseList.owned(house(new HouseOwner(66, 1, 5, 0, ""), "Bob")).toString());
        assertEquals("hL+|66;1;1", HouseList.owned(house(new HouseOwner(66, 1, 5, 1500, "1234____"), "Bob")).toString());
        assertEquals("hL-|66", HouseList.removed(house(null, "")).toString());
    }

    @Test
    void sale() {
        assertEquals("hCK66|1000", new OpenHouseSale(66, 1000).toString());
        assertEquals("hV", new HouseSaleClosed().toString());
        assertEquals("hSK66|1500", new HouseSalePriceChanged(66, 1500).toString());
        assertEquals("hBK66|1000", HousePurchaseResult.success(66, 1000).toString());
        assertEquals("hBEC1000", HousePurchaseResult.wrongPrice(1000).toString());
        assertEquals("hBE", HousePurchaseResult.failed().toString());
    }

    @Test
    void keyCode() {
        assertEquals("KCK0|8", new OpenKeyCode(OpenKeyCode.TYPE_UNLOCK, 8).toString());
        assertEquals("KCK1|8", new OpenKeyCode(OpenKeyCode.TYPE_CHANGE, 8).toString());
        assertEquals("KKK", new KeyCodeResult(true).toString());
        assertEquals("KKE", new KeyCodeResult(false).toString());
        assertEquals("KV", new KeyCodeClosed().toString());
    }
}
