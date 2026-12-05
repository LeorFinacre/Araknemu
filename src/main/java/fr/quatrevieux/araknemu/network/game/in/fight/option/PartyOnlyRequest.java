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

package fr.quatrevieux.araknemu.network.game.in.fight.option;

import fr.quatrevieux.araknemu.core.network.parser.Packet;
import fr.quatrevieux.araknemu.core.network.parser.ParsePacketException;
import fr.quatrevieux.araknemu.core.network.parser.SinglePacketParser;
import org.checkerframework.common.value.qual.MinLen;

/**
 * Toggle the party only option : only the members of the party of the leader can join the team
 * Also sent automatically by the client when the fight starts, if the option is enabled on the party panel
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Fights.as#L31
 */
public final class PartyOnlyRequest implements Packet {
    public static final class Parser implements SinglePacketParser<PartyOnlyRequest> {
        @Override
        public PartyOnlyRequest parse(String input) throws ParsePacketException {
            return new PartyOnlyRequest();
        }

        @Override
        public @MinLen(2) String code() {
            return "fP";
        }
    }
}
