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

package fr.quatrevieux.araknemu.game.job;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JobExperienceTest {
    @Test
    void level() {
        assertEquals(1, JobExperience.level(0));
        assertEquals(1, JobExperience.level(49));
        assertEquals(2, JobExperience.level(50));
        assertEquals(10, JobExperience.level(1911));
        assertEquals(30, JobExperience.level(19242));
        assertEquals(99, JobExperience.level(581686));
        assertEquals(100, JobExperience.level(581687));
        assertEquals(100, JobExperience.level(10000000));
    }

    @Test
    void min() {
        assertEquals(0, JobExperience.min(1));
        assertEquals(50, JobExperience.min(2));
        assertEquals(19242, JobExperience.min(30));
        assertEquals(581687, JobExperience.min(100));
        assertEquals(581687, JobExperience.min(150));
    }

    @Test
    void next() {
        assertEquals(50, JobExperience.next(1));
        assertEquals(20672, JobExperience.next(30));
        assertEquals(581687, JobExperience.next(99));
        assertEquals(581687, JobExperience.next(100));
    }

    @Test
    void max() {
        assertEquals(581687, JobExperience.max());
    }
}
