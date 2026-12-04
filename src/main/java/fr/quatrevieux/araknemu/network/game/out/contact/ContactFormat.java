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

package fr.quatrevieux.araknemu.network.game.out.contact;

import fr.quatrevieux.araknemu.data.constant.ContactType;
import fr.quatrevieux.araknemu.game.account.contact.ContactStatus;
import fr.quatrevieux.araknemu.game.player.GamePlayer;

/**
 * Utility for formatting contact packets
 */
final class ContactFormat {
    /**
     * State sent when the contact is online, but detailed information are hidden
     */
    private static final char STATE_UNKNOWN = '?';

    /**
     * State sent when the contact is online and not in fight
     */
    private static final char STATE_SOLO = '1';

    /**
     * State sent when the contact is in fight
     */
    private static final char STATE_FIGHT = '2';

    /**
     * Alignment sent when it's hidden or unavailable (no icon is displayed by the client)
     */
    private static final int NO_ALIGNMENT = -1;

    private ContactFormat() {
        // Utility class
    }

    /**
     * Get the packet prefix for the given contact type
     * "F" for friends, and "i" for enemies
     */
    static String prefix(ContactType type) {
        return type == ContactType.ENEMY ? "i" : "F";
    }

    /**
     * Format a contact entry
     *
     * Format:
     * - Offline contact: [pseudo]
     * - Online contact: [pseudo];[state];[name];[level];[alignment];[race];[gender];[gfxId]
     *
     * The state, level and alignment are only sent if the contact has added the owner as friend.
     * Otherwise, "?" is sent as state and level, and -1 as alignment.
     */
    static String entry(ContactStatus status) {
        final StringBuilder sb = new StringBuilder(status.entry().pseudo());
        final GamePlayer player = status.player().orElse(null);

        if (player == null) {
            return sb.toString();
        }

        if (status.detailed()) {
            sb
                .append(';').append(player.isFighting() ? STATE_FIGHT : STATE_SOLO)
                .append(';').append(player.name())
                .append(';').append(player.properties().experience().level())
                .append(';').append(NO_ALIGNMENT) // @todo send the alignment when implemented
            ;
        } else {
            sb
                .append(';').append(STATE_UNKNOWN)
                .append(';').append(player.name())
                .append(';').append('?')
                .append(';').append(NO_ALIGNMENT)
            ;
        }

        return sb
            .append(';').append(player.spriteInfo().race().ordinal())
            .append(';').append(player.spriteInfo().gender().ordinal())
            .append(';').append(player.spriteInfo().gfxId())
            .toString()
        ;
    }
}
