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
 * The guild cannot be created
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Guild.as#L125
 */
public final class GuildCreationError {
    private final String error;

    private GuildCreationError(String error) {
        this.error = error;
    }

    @Override
    public String toString() {
        return "gCE" + error;
    }

    /**
     * The player is already member of a guild
     */
    public static GuildCreationError alreadyInGuild() {
        return new GuildCreationError("a");
    }

    /**
     * The guild name is already used, or is invalid
     */
    public static GuildCreationError nameAlreadyUsed() {
        return new GuildCreationError("an");
    }

    /**
     * The emblem is already used by another guild
     */
    public static GuildCreationError emblemAlreadyUsed() {
        return new GuildCreationError("ae");
    }
}
