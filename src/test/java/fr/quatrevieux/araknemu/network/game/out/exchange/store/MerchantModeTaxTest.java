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

package fr.quatrevieux.araknemu.network.game.out.exchange.store;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MerchantModeTaxTest {
    @Test
    void generate() {
        assertEquals("Eq1500|1|2", new MerchantModeTax(1500, 0.001, 2).toString());
        assertEquals("Eq1500|0|0", new MerchantModeTax(1500, 0, 0).toString());
        assertEquals("Eq1500|2.5|4", new MerchantModeTax(1500, 0.0025, 4).toString());
        assertEquals("Eq1500|100|150", new MerchantModeTax(1500, 0.1, 150).toString());
    }
}
