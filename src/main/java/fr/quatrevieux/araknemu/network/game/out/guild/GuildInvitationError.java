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

package fr.quatrevieux.araknemu.network.game.out.guild;

/**
 * Error on guild invitation
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Guild.as#L547
 */
public final class GuildInvitationError {
    private final String error;

    private GuildInvitationError(String error) {
        this.error = error;
    }

    @Override
    public String toString() {
        return "gJE" + error;
    }

    /**
     * The target is already in a guild
     */
    public static GuildInvitationError alreadyInGuild() {
        return new GuildInvitationError("a");
    }

    /**
     * The inviter has not the right to invite
     */
    public static GuildInvitationError notEnoughRights() {
        return new GuildInvitationError("d");
    }

    /**
     * The target is not found or not connected
     */
    public static GuildInvitationError unknown() {
        return new GuildInvitationError("u");
    }

    /**
     * The target is busy
     */
    public static GuildInvitationError busy() {
        return new GuildInvitationError("o");
    }

    /**
     * The invitation is refused by the target
     *
     * @param targetName The name of the invited player
     */
    public static GuildInvitationError refused(String targetName) {
        return new GuildInvitationError("r" + targetName);
    }

    /**
     * The invitation is cancelled: close all invitation dialogs
     */
    public static GuildInvitationError cancelled() {
        return new GuildInvitationError("c");
    }
}
