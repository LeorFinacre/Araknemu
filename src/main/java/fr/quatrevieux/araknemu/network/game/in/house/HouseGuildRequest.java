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

package fr.quatrevieux.araknemu.network.game.in.house;

import fr.quatrevieux.araknemu.core.network.parser.Packet;
import fr.quatrevieux.araknemu.core.network.parser.ParsePacketException;
import fr.quatrevieux.araknemu.core.network.parser.SinglePacketParser;
import org.checkerframework.common.value.qual.MinLen;

/**
 * Manage the sharing of the house with the guild of the owner
 *
 * Formats :
 * - hG : get the sharing state
 * - hG+ : share the house
 * - hG- : stop sharing the house
 * - hG[rights] : change the rights of the guild
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Houses.as#L35
 */
public final class HouseGuildRequest implements Packet {
    private final Action action;
    private final int rights;

    public HouseGuildRequest(Action action, int rights) {
        this.action = action;
        this.rights = rights;
    }

    public Action action() {
        return action;
    }

    /**
     * The new rights of the guild
     * Only used by {@link Action#RIGHTS}
     */
    public int rights() {
        return rights;
    }

    public static enum Action {
        STATE,
        SHARE,
        UNSHARE,
        RIGHTS,
    }

    public static final class Parser implements SinglePacketParser<HouseGuildRequest> {
        @Override
        public HouseGuildRequest parse(String input) throws ParsePacketException {
            switch (input) {
                case "":
                    return new HouseGuildRequest(Action.STATE, 0);

                case "+":
                    return new HouseGuildRequest(Action.SHARE, 0);

                case "-":
                    return new HouseGuildRequest(Action.UNSHARE, 0);

                default:
                    try {
                        return new HouseGuildRequest(Action.RIGHTS, Integer.parseInt(input));
                    } catch (NumberFormatException e) {
                        throw new ParsePacketException(code() + input, "Invalid guild rights", e);
                    }
            }
        }

        @Override
        public @MinLen(2) String code() {
            return "hG";
        }
    }
}
