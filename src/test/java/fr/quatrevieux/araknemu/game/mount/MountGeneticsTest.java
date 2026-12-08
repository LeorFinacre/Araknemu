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

package fr.quatrevieux.araknemu.game.mount;

import fr.arakne.utils.value.helper.RandomUtil;
import fr.quatrevieux.araknemu.data.living.entity.mount.Mount;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MountGeneticsTest {
    private final MountGenetics genetics = new MountGenetics(new RandomUtil());

    private Mount mount(int model, String ancestors, String capacities) {
        return new Mount(1, 1, 1, model, "", 0, 1, 0, capacities, false, false, 0, false, 0, 0, 0, 0, 0, 0, 0, 0, ancestors);
    }

    @Test
    void generation() {
        assertEquals(1, MountGenetics.generation(10));
        assertEquals(2, MountGenetics.generation(46));
        assertEquals(10, MountGenetics.generation(86));
        assertEquals(1, MountGenetics.generation(1000));
        assertEquals(24, MountGenetics.gestationHours(10));
        assertEquals(78, MountGenetics.gestationHours(86));
    }

    @Test
    void ancestors() {
        Mount father = mount(10, "1,2,3,4,5,6,7,8,9,10,11,12,13,14", "");
        Mount mother = mount(18, ",,,,,,,,,,,,,", "");

        assertEquals("10,18,1,2,,,3,4,5,6,,,,", MountGenetics.ancestors(mother, father));
        assertEquals("18,10,,,1,2,,,,,3,4,5,6", MountGenetics.ancestors(father, mother));
        assertEquals("10,18,,,,,,,,,,,,", MountGenetics.ancestors(mount(18, "", ""), mount(10, "", "")));
    }

    @Test
    void model() {
        Mount rousse = mount(10, ",,,,,,,,,,,,,", "");
        Mount doree = mount(18, ",,,,,,,,,,,,,", "");

        assertEquals(10, genetics.model(rousse, rousse));
        assertEquals(10, genetics.model(mount(75, "", ""), rousse));

        List<Integer> crossing = Arrays.asList(10, 18, 46);

        for (int i = 0; i < 50; ++i) {
            assertTrue(crossing.contains(genetics.model(rousse, doree)));
        }
    }

    @Test
    void modelWithWildParentShouldUseTheDomesticModel() {
        Mount wildAmande = mount(1, ",,,,,,,,,,,,,", "");
        Mount doree = mount(18, ",,,,,,,,,,,,,", "");

        assertEquals(20, genetics.model(wildAmande, wildAmande));
        assertEquals(10, genetics.model(mount(6, "", ""), mount(6, "", "")));
        assertEquals(18, genetics.model(mount(74, "", ""), doree));

        List<Integer> crossing = Arrays.asList(18, 20, 33);
        boolean crossed = false;

        for (int i = 0; i < 100; ++i) {
            int model = genetics.model(doree, wildAmande);

            assertTrue(crossing.contains(model));
            crossed = crossed || model == 33;
        }

        assertTrue(crossed);
    }

    @Test
    void babiesAndCapacities() {
        Mount simple = mount(10, "", "");
        Mount reproductive = mount(10, "", "3");

        for (int i = 0; i < 50; ++i) {
            int babies = genetics.babies(simple, simple);
            assertTrue(babies >= 1 && babies <= 3);

            babies = genetics.babies(reproductive, reproductive);
            assertTrue(babies >= 4 && babies <= 8);

            for (int capacity : MountGenetics.capacities(mount(10, "", genetics.capacities(reproductive, simple)))) {
                assertTrue(capacity >= 1 && capacity <= MountGenetics.CAPACITIES_COUNT);
            }
        }

        assertEquals(Arrays.asList(1, 3), MountGenetics.capacities(mount(10, "", "1,3")));
    }
}
