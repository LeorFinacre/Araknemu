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
import org.checkerframework.common.value.qual.MinLen;

/**
 * Change the profile of a guild member
 *
 * Format: gP[member id]|[rank]|[experience percent]|[rights]
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Guild.as#L73
 */
public final class ChangeGuildMemberRequest implements Packet {
    private final int memberId;
    private final int rank;
    private final int experiencePercent;
    private final int rights;

    public ChangeGuildMemberRequest(int memberId, int rank, int experiencePercent, int rights) {
        this.memberId = memberId;
        this.rank = rank;
        this.experiencePercent = experiencePercent;
        this.rights = rights;
    }

    public int memberId() {
        return memberId;
    }

    public int rank() {
        return rank;
    }

    public int experiencePercent() {
        return experiencePercent;
    }

    public int rights() {
        return rights;
    }

    public static final class Parser implements SinglePacketParser<ChangeGuildMemberRequest> {
        @Override
        public ChangeGuildMemberRequest parse(String input) throws ParsePacketException {
            final PacketTokenizer tokenizer = tokenize(input, '|');

            return new ChangeGuildMemberRequest(
                tokenizer.nextInt(),
                tokenizer.nextInt(),
                tokenizer.nextInt(),
                tokenizer.nextInt()
            );
        }

        @Override
        public @MinLen(2) String code() {
            return "gP";
        }
    }
}
