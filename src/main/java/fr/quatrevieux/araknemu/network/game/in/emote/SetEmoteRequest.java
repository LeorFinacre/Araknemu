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

package fr.quatrevieux.araknemu.network.game.in.emote;

import fr.quatrevieux.araknemu.core.network.parser.Packet;
import fr.quatrevieux.araknemu.core.network.parser.ParsePacketException;
import fr.quatrevieux.araknemu.core.network.parser.SinglePacketParser;
import fr.quatrevieux.araknemu.util.ParseUtils;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.common.value.qual.MinLen;

/**
 * Play an emote
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Emotes.as#L19
 */
public final class SetEmoteRequest implements Packet {
    private final @NonNegative int emote;

    public SetEmoteRequest(@NonNegative int emote) {
        this.emote = emote;
    }

    /**
     * The requested emote id
     */
    public @NonNegative int emote() {
        return emote;
    }

    public static final class Parser implements SinglePacketParser<SetEmoteRequest> {
        @Override
        public SetEmoteRequest parse(String input) throws ParsePacketException {
            return new SetEmoteRequest(ParseUtils.parseNonNegativeInt(input));
        }

        @Override
        public @MinLen(2) String code() {
            return "eU";
        }
    }
}
