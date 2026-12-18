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
import fr.quatrevieux.araknemu.core.network.parser.PacketTokenizer;
import fr.quatrevieux.araknemu.core.network.parser.ParsePacketException;
import fr.quatrevieux.araknemu.core.network.parser.SinglePacketParser;
import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import org.checkerframework.common.value.qual.MinLen;

/**
 * Request for create a guild
 *
 * Format: gC[backgroundId]|[backgroundColor]|[symbolId]|[symbolColor]|[name]
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Guild.as#L21
 */
public final class CreateGuildRequest implements Packet {
    private final GuildEmblem emblem;
    private final String name;

    public CreateGuildRequest(GuildEmblem emblem, String name) {
        this.emblem = emblem;
        this.name = name;
    }

    public GuildEmblem emblem() {
        return emblem;
    }

    public String name() {
        return name;
    }

    public static final class Parser implements SinglePacketParser<CreateGuildRequest> {
        @Override
        public CreateGuildRequest parse(String input) throws ParsePacketException {
            final PacketTokenizer tokenizer = tokenize(input, '|');

            return new CreateGuildRequest(
                new GuildEmblem(
                    tokenizer.nextNonNegativeInt(),
                    tokenizer.nextNonNegativeInt(),
                    tokenizer.nextNonNegativeInt(),
                    tokenizer.nextNonNegativeInt()
                ),
                tokenizer.nextPart()
            );
        }

        @Override
        public @MinLen(2) String code() {
            return "gC";
        }
    }
}
