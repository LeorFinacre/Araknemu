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
import fr.quatrevieux.araknemu.data.constant.ContactType;
import org.checkerframework.common.value.qual.MinLen;

/**
 * Remove a friend (FD) or an enemy (iD)
 *
 * Format: [code][target] where target is prefixed by "*" for an account pseudo,
 * "%" or nothing for a character name
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Friends.as#L37
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Enemies.as#L37
 */
public final class RemoveContactRequest implements Packet {
    private final ContactType type;
    private final ContactTarget target;

    public RemoveContactRequest(ContactType type, ContactTarget target) {
        this.type = type;
        this.target = target;
    }

    /**
     * The contact type to remove
     */
    public ContactType type() {
        return type;
    }

    /**
     * The contact to remove
     */
    public ContactTarget target() {
        return target;
    }

    public static final class Parser implements SinglePacketParser<RemoveContactRequest> {
        private final ContactType type;

        public Parser(ContactType type) {
            this.type = type;
        }

        @Override
        public RemoveContactRequest parse(String input) throws ParsePacketException {
            return new RemoveContactRequest(type, ContactTarget.parse(code() + input, input));
        }

        @Override
        public @MinLen(2) String code() {
            switch (type) {
                case ENEMY:
                    return "iD";

                default:
                    return "FD";
            }
        }
    }
}
