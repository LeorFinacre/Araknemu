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

package fr.quatrevieux.araknemu.data.living.entity.guild;

import org.checkerframework.checker.index.qual.NonNegative;

/**
 * Membership of a character into a guild
 * A character can only be member of one guild
 */
public final class GuildMember {
    private final int playerId;
    private final int guildId;
    private @NonNegative int rank;
    private int rights;
    private @NonNegative int experiencePercent;
    private @NonNegative long givenExperience;

    /**
     * @param playerId The character id
     * @param guildId The guild id
     * @param rank The rank id
     * @param rights The rights, as bit set
     * @param experiencePercent The percent of earned experience given to the guild
     * @param givenExperience The total experience given to the guild
     */
    public GuildMember(int playerId, int guildId, @NonNegative int rank, int rights, @NonNegative int experiencePercent, @NonNegative long givenExperience) {
        this.playerId = playerId;
        this.guildId = guildId;
        this.rank = rank;
        this.rights = rights;
        this.experiencePercent = experiencePercent;
        this.givenExperience = givenExperience;
    }

    /**
     * Create a member entity used as primary key for repository operations
     *
     * @param playerId The character id
     */
    public GuildMember(int playerId) {
        this(playerId, 0, 0, 0, 0, 0);
    }

    public int playerId() {
        return playerId;
    }

    public int guildId() {
        return guildId;
    }

    public @NonNegative int rank() {
        return rank;
    }

    public void setRank(@NonNegative int rank) {
        this.rank = rank;
    }

    /**
     * The member rights, as bit set
     */
    public int rights() {
        return rights;
    }

    public void setRights(int rights) {
        this.rights = rights;
    }

    /**
     * The percent of earned experience given to the guild
     */
    public @NonNegative int experiencePercent() {
        return experiencePercent;
    }

    public void setExperiencePercent(@NonNegative int experiencePercent) {
        this.experiencePercent = experiencePercent;
    }

    /**
     * The total experience given to the guild
     */
    public @NonNegative long givenExperience() {
        return givenExperience;
    }

    public void setGivenExperience(@NonNegative long givenExperience) {
        this.givenExperience = givenExperience;
    }
}
