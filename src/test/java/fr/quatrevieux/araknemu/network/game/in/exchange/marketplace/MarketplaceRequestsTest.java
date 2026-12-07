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

package fr.quatrevieux.araknemu.network.game.in.exchange.marketplace;

import fr.quatrevieux.araknemu.core.network.parser.ParsePacketException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MarketplaceRequestsTest {
    @Test
    void templates() {
        assertEquals("EHT", new MarketplaceTemplatesRequest.Parser().code());
        assertEquals(48, new MarketplaceTemplatesRequest.Parser().parse("48").type());
        assertThrows(ParsePacketException.class, () -> new MarketplaceTemplatesRequest.Parser().parse("invalid"));
    }

    @Test
    void lines() {
        assertEquals("EHl", new MarketplaceLinesRequest.Parser().code());
        assertEquals(284, new MarketplaceLinesRequest.Parser().parse("284").templateId());
    }

    @Test
    void averagePrice() {
        assertEquals("EHP", new MarketplaceAveragePriceRequest.Parser().code());
        assertEquals(284, new MarketplaceAveragePriceRequest.Parser().parse("284").templateId());
    }

    @Test
    void buy() {
        MarketplaceBuyRequest packet = new MarketplaceBuyRequest.Parser().parse("12|2|500");

        assertEquals("EHB", new MarketplaceBuyRequest.Parser().code());
        assertEquals(12, packet.lineId());
        assertEquals(2, packet.lotIndex());
        assertEquals(500, packet.price());
        assertThrows(ParsePacketException.class, () -> new MarketplaceBuyRequest.Parser().parse("12|2"));
    }

    @Test
    void search() {
        MarketplaceSearchRequest packet = new MarketplaceSearchRequest.Parser().parse("48|284");

        assertEquals("EHS", new MarketplaceSearchRequest.Parser().code());
        assertEquals(48, packet.type());
        assertEquals(284, packet.templateId());
    }
}
