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

import fr.quatrevieux.araknemu.data.value.Geolocation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PrismAttackMessageTest {
    @Test
    void generate() {
        assertEquals("CA10340|3|-5", PrismAttackMessage.attacked(10340, new Geolocation(3, -5)).toString());
        assertEquals("CS10340|3|-5", PrismAttackMessage.survived(10340, new Geolocation(3, -5)).toString());
        assertEquals("CD10340|3|-5", PrismAttackMessage.died(10340, new Geolocation(3, -5)).toString());
    }
}
