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
 * Copyright (c) 2017-2020 Vincent Quatrevieux
 */

package fr.quatrevieux.araknemu.data.living.entity.player;

import fr.arakne.utils.value.Colors;
import fr.arakne.utils.value.constant.Gender;
import fr.arakne.utils.value.constant.Race;
import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.living.entity.WalletEntity;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.game.chat.ChannelType;
import fr.quatrevieux.araknemu.game.world.creature.characteristics.DefaultCharacteristics;
import fr.quatrevieux.araknemu.game.world.creature.characteristics.MutableCharacteristics;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.time.Instant;
import java.util.EnumSet;
import java.util.Set;

/**
 * Entity class for player
 */
@SuppressWarnings({"argument"}) // @todo refactor repository PK system
public final class Player implements WalletEntity {
    /**
     * Maximum (and initial) energy points of a player
     */
    public static final int MAX_ENERGY = 10000;

    private final int id;
    private final int accountId;
    private final int serverId;
    private String name;
    private Race race;
    private Gender gender;
    private Colors colors;
    private @Positive int level;
    private MutableCharacteristics stats;
    private Position position;
    private Set<ChannelType> channels;
    private @NonNegative int boostPoints;
    private @NonNegative int spellPoints;
    private @NonNegative int life;
    private @NonNegative long experience;
    private Position savedPosition;
    private @NonNegative long kamas;
    private @NonNegative long emotes;
    private @NonNegative int energy;
    private @Nullable Instant offlineSince;
    private Alignment alignment = Alignment.NEUTRAL;
    private @NonNegative int honor = 0;
    private @NonNegative int dishonor = 0;
    private boolean pvpEnabled = false;
    private @Nullable Instant alignmentChangedAt = null;
    private int spouseId = 0;
    private boolean doploonReset = false;
    private @NonNegative int alignmentLevel = 0;
    private int alignmentOrder = 0;

    public Player(int id, int accountId, int serverId, String name, Race race, Gender gender, Colors colors, @Positive int level, MutableCharacteristics stats, Position position, Set<ChannelType> channels, @NonNegative int boostPoints, @NonNegative int spellPoints, @NonNegative int life, @NonNegative long experience, Position savedPosition, @NonNegative long kamas, @NonNegative long emotes, @NonNegative int energy, @Nullable Instant offlineSince) {
        this.id = id;
        this.accountId = accountId;
        this.serverId = serverId;
        this.name = name;
        this.race = race;
        this.gender = gender;
        this.colors = colors;
        this.level = level;
        this.stats = stats;
        this.position = position;
        this.channels = channels;
        this.boostPoints = boostPoints;
        this.spellPoints = spellPoints;
        this.life = life;
        this.experience = experience;
        this.savedPosition = savedPosition;
        this.kamas = kamas;
        this.emotes = emotes;
        this.energy = energy;
        this.offlineSince = offlineSince;
    }

    public Player(int id, int accountId, int serverId, String name, Race race, Gender gender, Colors colors, @Positive int level, MutableCharacteristics stats, Position position, Set<ChannelType> channels, @NonNegative int boostPoints, @NonNegative int spellPoints, @NonNegative int life, @NonNegative long experience, Position savedPosition, @NonNegative long kamas, @NonNegative long emotes) {
        this(id, accountId, serverId, name, race, gender, colors, level, stats, position, channels, boostPoints, spellPoints, life, experience, savedPosition, kamas, emotes, MAX_ENERGY, null);
    }

    public Player(int id, int accountId, int serverId, String name, Race race, Gender gender, Colors colors, @Positive int level, MutableCharacteristics characteristics) {
        this(id, accountId, serverId, name, race, gender, colors, level, characteristics, new Position(0, 0), EnumSet.noneOf(ChannelType.class), 0, 0, Integer.MAX_VALUE, 0, new Position(0, 0), 0, 0);
    }

    public Player(int id) {
        this(id, 0, 0, null, null, null, null, 1, new DefaultCharacteristics());
    }

    public int id() {
        return id;
    }

    public int accountId() {
        return accountId;
    }

    public int serverId() {
        return serverId;
    }

    public String name() {
        return name;
    }

    public Race race() {
        return race;
    }

    public Gender gender() {
        return gender;
    }

    public Colors colors() {
        return colors;
    }

    public @Positive int level() {
        return level;
    }

    public void setLevel(@Positive int level) {
        this.level = level;
    }

    public MutableCharacteristics stats() {
        return stats;
    }

    public Position position() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = position;
    }

    public Set<ChannelType> channels() {
        return channels;
    }

    public void setChannels(Set<ChannelType> channels) {
        this.channels = channels;
    }

    public @NonNegative int boostPoints() {
        return boostPoints;
    }

    public void setBoostPoints(@NonNegative int boostPoints) {
        this.boostPoints = boostPoints;
    }

    public @NonNegative int spellPoints() {
        return spellPoints;
    }

    public void setSpellPoints(@NonNegative int spellPoints) {
        this.spellPoints = spellPoints;
    }

    public @NonNegative int life() {
        return life;
    }

    public void setLife(@NonNegative int life) {
        this.life = life;
    }

    public @NonNegative long experience() {
        return experience;
    }

    public void setExperience(@NonNegative long experience) {
        this.experience = experience;
    }

    public Position savedPosition() {
        return savedPosition;
    }

    public void setSavedPosition(Position savedPosition) {
        this.savedPosition = savedPosition;
    }

    @Override
    public @NonNegative long kamas() {
        return kamas;
    }

    @Override
    public void setKamas(@NonNegative long kamas) {
        this.kamas = kamas;
    }

    public @NonNegative long emotes() {
        return emotes;
    }

    public void setEmotes(@NonNegative long emotes) {
        this.emotes = emotes;
    }

    /**
     * The energy points of the player, between 0 and {@link Player#MAX_ENERGY}
     * A player without energy is dead
     */
    public @NonNegative int energy() {
        return energy;
    }

    public void setEnergy(@NonNegative int energy) {
        this.energy = energy;
    }

    /**
     * The instant of the disconnection of the player, used to compute the energy recovered while offline
     * Null if the player is online, or if the offline recovery has already been applied
     */
    public @Nullable Instant offlineSince() {
        return offlineSince;
    }

    public void setOfflineSince(@Nullable Instant offlineSince) {
        this.offlineSince = offlineSince;
    }

    /**
     * The alignment of the player. Neutral by default
     */
    public Alignment alignment() {
        return alignment;
    }

    public void setAlignment(Alignment alignment) {
        this.alignment = alignment;
    }

    /**
     * The honor points of the player, which give its grade
     */
    public @NonNegative int honor() {
        return honor;
    }

    public void setHonor(@NonNegative int honor) {
        this.honor = honor;
    }

    /**
     * The dishonor points of the player
     */
    public @NonNegative int dishonor() {
        return dishonor;
    }

    public void setDishonor(@NonNegative int dishonor) {
        this.dishonor = dishonor;
    }

    /**
     * Is the PvP mode (wings) enabled ?
     */
    public boolean pvpEnabled() {
        return pvpEnabled;
    }

    public void setPvpEnabled(boolean pvpEnabled) {
        this.pvpEnabled = pvpEnabled;
    }

    /**
     * The last time the alignment was changed, or null if it never changed
     */
    public @Nullable Instant alignmentChangedAt() {
        return alignmentChangedAt;
    }

    public void setAlignmentChangedAt(@Nullable Instant alignmentChangedAt) {
        this.alignmentChangedAt = alignmentChangedAt;
    }

    /**
     * The id of the spouse character, or 0 if the player is not married
     */
    public int spouseId() {
        return spouseId;
    }

    public void setSpouseId(int spouseId) {
        this.spouseId = spouseId;
    }

    /**
     * Does the characteristics have been reset against a doploon (allowed once per character)
     */
    public boolean doploonReset() {
        return doploonReset;
    }

    public void setDoploonReset(boolean doploonReset) {
        this.doploonReset = doploonReset;
    }

    /**
     * The alignment level (from 0 to 100), which gives the specialization of the player in its order
     */
    public @NonNegative int alignmentLevel() {
        return alignmentLevel;
    }

    public void setAlignmentLevel(@NonNegative int alignmentLevel) {
        this.alignmentLevel = alignmentLevel;
    }

    /**
     * The alignment order joined by the player (key of A.o in the alignment lang file), or 0 if the player has not joined an order
     */
    public int alignmentOrder() {
        return alignmentOrder;
    }

    public void setAlignmentOrder(int alignmentOrder) {
        this.alignmentOrder = alignmentOrder;
    }

    /**
     * Create a new player with new race
     *
     * @param newId The new race
     */
    public Player withId(int newId) {
        final Player player = new Player(
            newId,
            accountId,
            serverId,
            name,
            race,
            gender,
            colors,
            level,
            stats,
            position,
            channels,
            boostPoints,
            spellPoints,
            life,
            experience,
            savedPosition,
            kamas,
            emotes,
            energy,
            offlineSince
        );

        player.alignment = alignment;
        player.honor = honor;
        player.dishonor = dishonor;
        player.pvpEnabled = pvpEnabled;
        player.alignmentChangedAt = alignmentChangedAt;
        player.spouseId = spouseId;
        player.doploonReset = doploonReset;
        player.alignmentLevel = alignmentLevel;
        player.alignmentOrder = alignmentOrder;

        return player;
    }

    /**
     * Constructor for character creation
     * The player race will be set to -1
     */
    public static Player forCreation(int accountId, int serverId, String name, Race race, Gender gender, Colors colors) {
        return new Player(-1, accountId, serverId, name, race, gender, colors, 1, new DefaultCharacteristics());
    }

    /**
     * Get a player for load for entering game
     *
     * @see fr.quatrevieux.araknemu.data.living.repository.player.PlayerRepository#getForGame(Player)
     */
    public static Player forGame(int playerId, int accountId, int serverId) {
        return new Player(playerId, accountId, serverId, null, null, null, null, 1, null, null, null, 0, 0, Integer.MAX_VALUE, 0, null, 0, 0);
    }
}
