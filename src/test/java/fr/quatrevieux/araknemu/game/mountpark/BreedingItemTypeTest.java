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

package fr.quatrevieux.araknemu.game.mountpark;

import fr.quatrevieux.araknemu.data.living.entity.mount.Mount;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BreedingItemTypeTest {
    private Mount mount() {
        return new Mount(1, 1, 1, 18, "", 0, 1, 0, "", false, false, Mount.LOCATION_PARK, false, 0, 0, 0, 0, 0, 0, 0, 0, "");
    }

    @Test
    void byItem() {
        assertSame(BreedingItemType.DRINKING_TROUGH, BreedingItemType.byItem(7590));
        assertSame(BreedingItemType.DRINKING_TROUGH, BreedingItemType.byItem(7682));
        assertSame(BreedingItemType.FEEDING_TROUGH, BreedingItemType.byItem(7606));
        assertSame(BreedingItemType.SLAPPER, BreedingItemType.byItem(7625));
        assertSame(BreedingItemType.SLAPPER, BreedingItemType.byItem(7760));
        assertSame(BreedingItemType.CARESSER, BreedingItemType.byItem(7628));
        assertSame(BreedingItemType.DRAGOBUTT, BreedingItemType.byItem(7634));
        assertSame(BreedingItemType.LIGHTNING_THROWER, BreedingItemType.byItem(7798));
        assertNull(BreedingItemType.byItem(597));
    }

    @Test
    void breakable() {
        assertFalse(BreedingItemType.breakable(7605));
        assertFalse(BreedingItemType.breakable(7798));
        assertTrue(BreedingItemType.breakable(7590));
    }

    @Test
    void serenity() {
        Mount mount = mount();

        BreedingItemType.CARESSER.touch(mount, 1500);
        assertEquals(15, mount.serenity());
        assertEquals(1, mount.tiredness());

        BreedingItemType.SLAPPER.touch(mount, 3000);
        assertEquals(-15, mount.serenity());
        assertEquals(2, mount.tiredness());

        mount.setSerenity(-9999);
        BreedingItemType.SLAPPER.touch(mount, 3000);
        assertEquals(-10000, mount.serenity());
    }

    @Test
    void staminaOnlyWithNegativeSerenity() {
        Mount mount = mount();

        BreedingItemType.LIGHTNING_THROWER.touch(mount, 1000);
        assertEquals(0, mount.stamina());
        assertEquals(1, mount.tiredness());

        mount.setSerenity(-1);
        BreedingItemType.LIGHTNING_THROWER.touch(mount, 1000);
        assertEquals(10, mount.stamina());
    }

    @Test
    void loveOnlyWithPositiveSerenity() {
        Mount mount = mount();

        BreedingItemType.DRAGOBUTT.touch(mount, 1000);
        assertEquals(0, mount.love());

        mount.setSerenity(1);
        BreedingItemType.DRAGOBUTT.touch(mount, 1000);
        assertEquals(10, mount.love());
    }

    @Test
    void maturityWithMediumSerenity() {
        Mount mount = mount();

        BreedingItemType.DRINKING_TROUGH.touch(mount, 1000);
        assertEquals(10, mount.maturity());

        mount.setSerenity(2001);
        BreedingItemType.DRINKING_TROUGH.touch(mount, 1000);
        assertEquals(10, mount.maturity());

        mount.setSerenity(-2000);
        BreedingItemType.DRINKING_TROUGH.touch(mount, 1000);
        assertEquals(20, mount.maturity());
    }

    @Test
    void feedingTrough() {
        Mount mount = mount();
        mount.setTiredness(30);

        BreedingItemType.FEEDING_TROUGH.touch(mount, 5000);
        assertEquals(10, mount.energy());
        assertEquals(10, mount.tiredness());
    }

    @Test
    void wornOutItemOnlyAddsTiredness() {
        Mount mount = mount();

        BreedingItemType.CARESSER.touch(mount, 0);
        assertEquals(0, mount.serenity());
        assertEquals(1, mount.tiredness());
    }

    @Test
    void tirednessBonus() {
        Mount mount = mount();

        assertEquals(1, BreedingItemType.tirednessBonus(mount));
        mount.setTiredness(165);
        assertEquals(1.15, BreedingItemType.tirednessBonus(mount));
        mount.setTiredness(190);
        assertEquals(1.5, BreedingItemType.tirednessBonus(mount));
        mount.setTiredness(235);
        assertEquals(3, BreedingItemType.tirednessBonus(mount));

        mount.setTiredness(200);
        BreedingItemType.CARESSER.touch(mount, 1000);
        assertEquals(15, mount.serenity());
    }
}
