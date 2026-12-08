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

package fr.quatrevieux.araknemu.network.game.in.game;

import fr.quatrevieux.araknemu.core.network.parser.Packet;
import fr.quatrevieux.araknemu.core.network.parser.ParsePacketException;
import fr.quatrevieux.araknemu.core.network.parser.SinglePacketParser;
import org.checkerframework.common.value.qual.MinLen;

/**
 * Change the PvP mode (wings) : ask the cost to disable it (GP*), enable it (GP+) or disable it (GP-)
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Game.as#L65
 *
 * @param action The requested action
 */
public record PvpModeRequest(Action action) implements Packet {
    public enum Action {
        ASK_DISABLE,
        ENABLE,
        DISABLE,
    }

    public static final class Parser implements SinglePacketParser<PvpModeRequest> {
        @Override
        public PvpModeRequest parse(String input) throws ParsePacketException {
            final Action action = switch (input) {
                case "*" -> Action.ASK_DISABLE;
                case "+" -> Action.ENABLE;
                case "-" -> Action.DISABLE;
                default -> throw new ParsePacketException("GP" + input, "Invalid PvP mode action");
            };

            return new PvpModeRequest(action);
        }

        @Override
        public @MinLen(2) String code() {
            return "GP";
        }
    }
}
