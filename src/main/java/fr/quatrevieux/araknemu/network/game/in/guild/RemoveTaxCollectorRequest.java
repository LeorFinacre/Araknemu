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

package fr.quatrevieux.araknemu.network.game.in.guild;

import fr.quatrevieux.araknemu.core.network.parser.Packet;
import fr.quatrevieux.araknemu.core.network.parser.ParsePacketException;
import fr.quatrevieux.araknemu.core.network.parser.SinglePacketParser;
import org.checkerframework.common.value.qual.MinLen;

/**
 * Remove a tax collector placed on the current map
 * Sent by the "remove" item of the tax collector menu on map
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Guild.as#L111
 */
public final class RemoveTaxCollectorRequest implements Packet {
    private final int spriteId;

    public RemoveTaxCollectorRequest(int spriteId) {
        this.spriteId = spriteId;
    }

    /**
     * The sprite id of the tax collector
     */
    public int spriteId() {
        return spriteId;
    }

    public static final class Parser implements SinglePacketParser<RemoveTaxCollectorRequest> {
        @Override
        public RemoveTaxCollectorRequest parse(String input) throws ParsePacketException {
            try {
                return new RemoveTaxCollectorRequest(Integer.parseInt(input));
            } catch (NumberFormatException e) {
                throw new ParsePacketException(code() + input, "Invalid tax collector id", e);
            }
        }

        @Override
        public @MinLen(2) String code() {
            return "gF";
        }
    }
}
