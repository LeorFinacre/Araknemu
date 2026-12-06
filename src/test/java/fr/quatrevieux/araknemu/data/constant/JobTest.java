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

package fr.quatrevieux.araknemu.data.constant;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JobTest {
    @Test
    void byId() {
        assertSame(Job.LUMBERJACK, Job.byId(2));
        assertSame(Job.COSTUMAGUS, Job.byId(64));
        assertNull(Job.byId(1));
        assertNull(Job.byId(66));
    }

    @Test
    void specialization() {
        assertFalse(Job.JEWELLER.specialization());
        assertNull(Job.JEWELLER.parent());
        assertTrue(Job.JEWELMAGUS.specialization());
        assertSame(Job.JEWELLER, Job.JEWELMAGUS.parent());
    }

    @Test
    void count() {
        assertEquals(33, Job.values().length);
        assertEquals(11, Arrays.stream(Job.values()).filter(Job::specialization).count());
    }
}
