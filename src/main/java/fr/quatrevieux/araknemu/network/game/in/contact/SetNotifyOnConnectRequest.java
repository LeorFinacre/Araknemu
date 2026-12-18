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

package fr.quatrevieux.araknemu.network.game.in.contact;

import fr.quatrevieux.araknemu.core.network.parser.Packet;
import fr.quatrevieux.araknemu.core.network.parser.ParsePacketException;
import fr.quatrevieux.araknemu.core.network.parser.SinglePacketParser;
import org.checkerframework.common.value.qual.MinLen;

/**
 * Enable or disable the friend connection notification
 *
 * Format: FO[+|-]
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Friends.as#L53
 */
public final class SetNotifyOnConnectRequest implements Packet {
    private final boolean enabled;

    public SetNotifyOnConnectRequest(boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * Should the notification be enabled ?
     */
    public boolean enabled() {
        return enabled;
    }

    public static final class Parser implements SinglePacketParser<SetNotifyOnConnectRequest> {
        @Override
        public SetNotifyOnConnectRequest parse(String input) throws ParsePacketException {
            switch (input) {
                case "+":
                    return new SetNotifyOnConnectRequest(true);

                case "-":
                    return new SetNotifyOnConnectRequest(false);

                default:
                    throw new ParsePacketException(code() + input, "Expects + or -");
            }
        }

        @Override
        public @MinLen(2) String code() {
            return "FO";
        }
    }
}
