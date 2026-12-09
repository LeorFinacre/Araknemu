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

package fr.quatrevieux.araknemu.game.guild;

import fr.arakne.utils.value.constant.Gender;
import fr.arakne.utils.value.constant.Race;
import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.living.entity.guild.GuildMember;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.world.util.Sender;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.time.Duration;
import java.time.Instant;

/**
 * Member of a guild
 * The member is always available, even if the character is offline
 */
public final class GameGuildMember implements Sender {
    /**
     * Rank of a newly recruited member
     */
    public static final int RANK_NEW = 0;

    /**
     * Rank of the guild leader
     */
    public static final int RANK_BOSS = 1;

    /**
     * Rank given to the previous leader when the leadership is transferred
     */
    public static final int RANK_SECOND_IN_COMMAND = 2;

    private final GameGuild guild;
    private final GuildMember entity;
    private final String name;
    private final Race race;
    private final Gender gender;
    private @Positive int level;
    private Alignment alignment;
    private @Nullable GamePlayer player;
    private @Nullable Instant lastConnection;

    /**
     * @param guild The guild
     * @param entity The membership entity
     * @param name The character name
     * @param race The character race
     * @param gender The character gender
     * @param level The character level, used when the character is offline
     * @param alignment The character alignment, used when the character is offline
     */
    public GameGuildMember(GameGuild guild, GuildMember entity, String name, Race race, Gender gender, @Positive int level, Alignment alignment) {
        this(guild, entity, name, race, gender, level, alignment, null);
    }

    /**
     * @param guild The guild
     * @param entity The membership entity
     * @param name The character name
     * @param race The character race
     * @param gender The character gender
     * @param level The character level, used when the character is offline
     * @param alignment The character alignment, used when the character is offline
     * @param lastConnection The disconnection instant of the character, or null if unknown
     */
    public GameGuildMember(GameGuild guild, GuildMember entity, String name, Race race, Gender gender, @Positive int level, Alignment alignment, @Nullable Instant lastConnection) {
        this.lastConnection = lastConnection;
        this.alignment = alignment;
        this.guild = guild;
        this.entity = entity;
        this.name = name;
        this.race = race;
        this.gender = gender;
        this.level = level;
    }

    /**
     * The guild of the member
     */
    public GameGuild guild() {
        return guild;
    }

    /**
     * The character id
     */
    public int id() {
        return entity.playerId();
    }

    /**
     * The character name
     */
    public String name() {
        return name;
    }

    /**
     * The character level
     */
    public @Positive int level() {
        final GamePlayer player = this.player;

        return player != null ? player.properties().experience().level() : level;
    }

    /**
     * The character alignment
     */
    public Alignment alignment() {
        final GamePlayer player = this.player;

        return player != null ? player.properties().alignment().side() : alignment;
    }

    /**
     * The character sprite id
     */
    public int gfxId() {
        return 10 * race.ordinal() + gender.ordinal();
    }

    /**
     * The member rank id
     */
    public @NonNegative int rank() {
        return entity.rank();
    }

    /**
     * The member rights, as bit set
     *
     * @see GuildRight
     */
    public int rights() {
        return entity.rights();
    }

    /**
     * Is the guild leader ?
     */
    public boolean isBoss() {
        return GuildRight.BOSS.in(entity.rights());
    }

    /**
     * Check if the member has the given right
     * The guild leader has all rights
     *
     * @param right The right to check
     */
    public boolean can(GuildRight right) {
        return isBoss() || right.in(entity.rights());
    }

    /**
     * The percent of earned experience given to the guild
     */
    public @NonNegative int experiencePercent() {
        return entity.experiencePercent();
    }

    /**
     * The total experience given to the guild
     */
    public @NonNegative long givenExperience() {
        return entity.givenExperience();
    }

    /**
     * Is the character connected ?
     */
    public boolean isOnline() {
        return player != null;
    }

    /**
     * Number of hours since the last connection of the character
     * Returns 0 if the character is online, or if its last connection is unknown
     */
    public @NonNegative long hoursSinceLastConnection() {
        final Instant lastConnection = this.lastConnection;

        if (player != null || lastConnection == null) {
            return 0;
        }

        return Math.max(0, Duration.between(lastConnection, Instant.now()).toHours());
    }

    /**
     * Get the connected character
     *
     * @return The player, or null if offline
     */
    public @Nullable GamePlayer player() {
        return player;
    }

    @Override
    public void send(Object packet) {
        final GamePlayer player = this.player;

        if (player != null) {
            player.send(packet);
        }
    }

    /**
     * Change the rank and the rights of the member, according to the rights of the changer
     * The boss can change everything, except its own rank and rights.
     * Other members can change rank and rights of non-boss members if they have the corresponding right,
     * but they cannot give the boss rank or right.
     * Leadership transfer is not handled here.
     *
     * @param changer The member who performs the change
     * @param rank The new rank
     * @param rights The new rights
     */
    void changeRankAndRights(GameGuildMember changer, @NonNegative int rank, int rights) {
        if (changer.isBoss()) {
            if (changer != this) {
                entity.setRank(rank);
                entity.setRights(rights & ~GuildRight.BOSS.value());
            }

            return;
        }

        if (isBoss()) {
            return;
        }

        if (changer.can(GuildRight.MANAGE_RANKS) && rank != RANK_BOSS) {
            entity.setRank(rank);
        }

        if (changer.can(GuildRight.MANAGE_RIGHTS) && !GuildRight.BOSS.in(rights)) {
            entity.setRights(rights);
        }
    }

    /**
     * Link the connected character to the member
     */
    void attach(GamePlayer player) {
        this.player = player;
        player.setGuildMember(this);
    }

    /**
     * Unlink the character, when it disconnect or leave the guild
     * The current level is kept for display it while offline, and the disconnection instant is saved
     */
    void detach() {
        level = level();
        alignment = alignment();

        final GamePlayer player = this.player;

        if (player != null && player.guildMember() == this) {
            player.setGuildMember(null);
        }

        this.player = null;
        this.lastConnection = Instant.now();
    }

    GuildMember entity() {
        return entity;
    }
}
