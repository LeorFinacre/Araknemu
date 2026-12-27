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

package fr.quatrevieux.araknemu.network.game.out.alignment;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PrismDefenseInformationTest {
    @Test
    void generate() {
        assertEquals("CIJ0;45000;60000;7", PrismDefenseInformation.attacked(Duration.ofSeconds(45), Duration.ofMinutes(1), 7).toString());
        assertEquals("CIJ-1", PrismDefenseInformation.notAttacked().toString());
        assertEquals("CIJ-2", PrismDefenseInformation.fighting().toString());
        assertEquals("CIJ-3", PrismDefenseInformation.noPrism().toString());
    }
}
