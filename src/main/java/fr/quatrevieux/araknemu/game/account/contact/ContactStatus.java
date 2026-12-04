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

package fr.quatrevieux.araknemu.game.account.contact;

import fr.quatrevieux.araknemu.game.player.GamePlayer;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.Optional;

/**
 * Snapshot of a contact entry with its online state, as seen by the owner of the contact list
 */
public final class ContactStatus {
    private final ContactEntry entry;
    private final @Nullable GamePlayer player;
    private final boolean detailed;

    /**
     * @param entry The contact entry
     * @param player The online character of the contact, or null if the contact is offline
     * @param detailed Does the owner is allowed to see detailed information (i.e. state, level and alignment) of the contact ?
     */
    public ContactStatus(ContactEntry entry, @Nullable GamePlayer player, boolean detailed) {
        this.entry = entry;
        this.player = player;
        this.detailed = detailed && player != null;
    }

    /**
     * The contact entry
     */
    public ContactEntry entry() {
        return entry;
    }

    /**
     * The currently online character of the contact
     * The optional is empty if the contact is offline
     */
    public Optional<GamePlayer> player() {
        return Optional.ofNullable(player);
    }

    /**
     * Check if the contact is online
     */
    public boolean online() {
        return player != null;
    }

    /**
     * Check if detailed information (state, level and alignment) of the contact can be displayed
     *
     * Detailed information are only visible if the contact is online, and has added the owner as friend
     */
    public boolean detailed() {
        return detailed;
    }
}
