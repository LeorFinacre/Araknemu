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

package fr.quatrevieux.araknemu.game.exploration.house;

import fr.quatrevieux.araknemu.data.living.entity.account.HouseOwner;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.data.world.entity.environment.House;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameHouseTest {
    private final House entity = new House(66, new Position[] {new Position(10300, 194)}, new Position(10340, 200), 1000);

    @Test
    void withoutOwner() {
        GameHouse house = new GameHouse(entity, null, "");

        assertEquals(66, house.id());
        assertArrayEquals(new Position[] {new Position(10300, 194)}, house.doors());
        assertEquals(new Position(10340, 200), house.entrance());
        assertFalse(house.owned());
        assertFalse(house.ownedBy(1));
        assertNull(house.owner());
        assertEquals("", house.ownerPseudo());
        assertTrue(house.forSale());
        assertEquals(1000, house.price());
        assertFalse(house.locked());
        assertFalse(house.checkCode(""));
    }

    @Test
    void withOwner() {
        HouseOwner owner = new HouseOwner(66, 1, 5, 0, "");
        GameHouse house = new GameHouse(entity, owner, "Bob");

        assertTrue(house.owned());
        assertTrue(house.ownedBy(5));
        assertFalse(house.ownedBy(1));
        assertSame(owner, house.owner());
        assertEquals("Bob", house.ownerPseudo());
        assertFalse(house.forSale());
        assertEquals(0, house.price());
        assertFalse(house.locked());

        owner.setSalePrice(1500);
        owner.setLockCode("1234____");

        assertTrue(house.forSale());
        assertEquals(1500, house.price());
        assertTrue(house.locked());
        assertTrue(house.checkCode("1234____"));
        assertFalse(house.checkCode("1234"));
    }

    @Test
    void setOwner() {
        GameHouse house = new GameHouse(entity, null, "");
        HouseOwner owner = new HouseOwner(66, 1, 5, 0, "");

        house.setOwner(owner, "Bob");

        assertSame(owner, house.owner());
        assertEquals("Bob", house.ownerPseudo());

        house.setOwner(null, "");

        assertFalse(house.owned());
    }
}
