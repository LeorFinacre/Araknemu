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

package fr.quatrevieux.araknemu.network.game.in.alignment;

import fr.quatrevieux.araknemu.core.network.parser.Packet;
import fr.quatrevieux.araknemu.core.network.parser.ParsePacketException;
import fr.quatrevieux.araknemu.core.network.parser.SinglePacketParser;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.common.value.qual.MinLen;

/**
 * Register as defender of the prism of the current subarea (join), leave the defense (leave),
 * or switch the place with another defender (switch)
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Conquest.as#L32
 *
 * @param action The requested action
 * @param target The other defender id, for {@link Action#SWITCH}
 */
public record PrismFightRequest(Action action, @Nullable Integer target) implements Packet {
    public enum Action {
        JOIN,
        LEAVE,
        SWITCH,
    }

    public static final class Parser implements SinglePacketParser<PrismFightRequest> {
        @Override
        public PrismFightRequest parse(String input) throws ParsePacketException {
            if (input.isEmpty()) {
                throw new ParsePacketException(code() + input, "Missing action");
            }

            return switch (input.charAt(0)) {
                case 'J' -> new PrismFightRequest(Action.JOIN, null);
                case 'V' -> new PrismFightRequest(Action.LEAVE, null);
                case 'S' -> new PrismFightRequest(Action.SWITCH, parseTarget(input));
                default -> throw new ParsePacketException(code() + input, "Invalid action");
            };
        }

        @Override
        public @MinLen(2) String code() {
            return "CF";
        }

        @SuppressWarnings("argument") // The input is not empty : checked by parse()
        private int parseTarget(String input) {
            try {
                return Integer.parseInt(input.substring(1));
            } catch (NumberFormatException e) {
                throw new ParsePacketException(code() + input, "Invalid target");
            }
        }
    }
}
