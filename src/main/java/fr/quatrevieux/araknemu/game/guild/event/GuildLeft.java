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

package fr.quatrevieux.araknemu.game.guild.event;

import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GameGuildMember;

/**
 * The player has left its guild, or has been kicked
 * This event is dispatched on the player dispatcher, only if the player is online
 */
public final class GuildLeft {
    private final GameGuild guild;
    private final GameGuildMember member;
    private final String kickedBy;

    /**
     * @param guild The left guild
     * @param member The removed member
     * @param kickedBy Name of the member who performs the kick. This is the member name if it leaves the guild by itself
     */
    public GuildLeft(GameGuild guild, GameGuildMember member, String kickedBy) {
        this.guild = guild;
        this.member = member;
        this.kickedBy = kickedBy;
    }

    public GameGuild guild() {
        return guild;
    }

    public GameGuildMember member() {
        return member;
    }

    /**
     * Name of the member who performs the kick
     * This is the member name if it leaves the guild by itself
     */
    public String kickedBy() {
        return kickedBy;
    }

    /**
     * Does the player left the guild by itself ?
     */
    public boolean isVoluntary() {
        return kickedBy.equals(member.name());
    }
}
