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

import fr.quatrevieux.araknemu.core.network.parser.Packet;
import fr.quatrevieux.araknemu.core.network.parser.PacketTokenizer;
import fr.quatrevieux.araknemu.core.network.parser.ParsePacketException;
import fr.quatrevieux.araknemu.core.network.parser.SinglePacketParser;
import org.checkerframework.common.value.qual.MinLen;

/**
 * Request the lines of an item template
 *
 * Format : EHl[templateId]
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Exchange.as#L92
 */
public final class MarketplaceLinesRequest implements Packet {
    private final int templateId;

    public MarketplaceLinesRequest(int templateId) {
        this.templateId = templateId;
    }

    /**
     * The item template id
     */
    public int templateId() {
        return templateId;
    }

    public static final class Parser implements SinglePacketParser<MarketplaceLinesRequest> {
        @Override
        public MarketplaceLinesRequest parse(String input) throws ParsePacketException {
            final PacketTokenizer tokenizer = tokenize(input, '|');

            return new MarketplaceLinesRequest(tokenizer.nextInt());
        }

        @Override
        public @MinLen(2) String code() {
            return "EHl";
        }
    }
}
