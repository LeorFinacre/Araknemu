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

package fr.quatrevieux.araknemu.game.monster.archmonster;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ArchmonsterServiceTest {
    @Test
    void spawnAndRelease() {
        ArchmonsterService service = new ArchmonsterService(10, Duration.ofHours(6), Duration.ofHours(18));

        assertEquals(10, service.chance());
        assertTrue(service.available(2343));
        assertTrue(service.spawn(2343));
        assertFalse(service.available(2343));
        assertFalse(service.spawn(2343));
        assertEquals(1, service.aliveCount());

        service.release(2343);

        assertTrue(service.available(2343));
        assertEquals(0, service.aliveCount());
        assertTrue(service.spawn(2343));
    }

    @Test
    void captureShouldBlockTheRespawn() {
        ArchmonsterService service = new ArchmonsterService(10, Duration.ofHours(6), Duration.ofHours(18));

        service.spawn(2343);
        service.capture(2343);

        assertEquals(0, service.aliveCount());
        assertFalse(service.available(2343));
        assertFalse(service.spawn(2343));
        assertTrue(service.available(2344));
    }

    @Test
    void captureWithoutDelay() {
        ArchmonsterService service = new ArchmonsterService(10, Duration.ZERO, Duration.ZERO);

        service.spawn(2343);
        service.capture(2343);

        assertTrue(service.available(2343));
    }
}
