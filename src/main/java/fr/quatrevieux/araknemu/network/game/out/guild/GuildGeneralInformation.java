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

import fr.quatrevieux.araknemu.game.guild.GameGuild;

/**
 * General information of the guild
 *
 * Format: gIG[valid]|[level]|[current level experience]|[experience]|[next level experience]
 * The next level experience is -1 if the guild has reached the maximum level
 */
public final class GuildGeneralInformation {
    /**
     * Minimal number of members for a valid guild
     */
    public static final int VALID_GUILD_MEMBERS = 10;

    private final GameGuild guild;

    public GuildGeneralInformation(GameGuild guild) {
        this.guild = guild;
    }

    @Override
    public String toString() {
        return "gIG" +
            (guild.members().size() >= VALID_GUILD_MEMBERS ? "1" : "0") + "|" +
            guild.level() + "|" +
            guild.currentLevelExperience() + "|" +
            guild.experience() + "|" +
            (guild.level() < GameGuild.MAX_LEVEL ? guild.nextLevelExperience() : -1)
        ;
    }
}
