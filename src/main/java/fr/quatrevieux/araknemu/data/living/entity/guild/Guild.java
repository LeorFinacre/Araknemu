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

import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Guild entity
 */
public final class Guild {
    private final int id;
    private final int serverId;
    private final String name;
    private final GuildEmblem emblem;
    private @Positive int level;
    private @NonNegative long experience;
    private @NonNegative int boostPoints;
    private @NonNegative int taxCollectorPods;
    private @NonNegative int taxCollectorProspecting;
    private @NonNegative int taxCollectorWisdom;
    private @NonNegative int maxTaxCollectors;
    private final Map<Integer, Integer> spells;
    private final Instant creationDate;

    /**
     * @param id The guild id
     * @param serverId The game server id
     * @param name The guild name
     * @param emblem The guild emblem
     * @param level The current level
     * @param experience The current experience
     * @param boostPoints Remaining points to spend on tax collector boosts
     * @param taxCollectorPods Tax collectors pods
     * @param taxCollectorProspecting Tax collectors prospecting
     * @param taxCollectorWisdom Tax collectors wisdom
     * @param maxTaxCollectors Maximum number of tax collectors
     * @param spells Tax collector spells level, indexed by the spell id. A level 0 means not learned.
     */
    public Guild(int id, int serverId, String name, GuildEmblem emblem, @Positive int level, @NonNegative long experience, @NonNegative int boostPoints, @NonNegative int taxCollectorPods, @NonNegative int taxCollectorProspecting, @NonNegative int taxCollectorWisdom, @NonNegative int maxTaxCollectors, Map<Integer, Integer> spells, Instant creationDate) {
        this.id = id;
        this.serverId = serverId;
        this.name = name;
        this.emblem = emblem;
        this.level = level;
        this.experience = experience;
        this.boostPoints = boostPoints;
        this.taxCollectorPods = taxCollectorPods;
        this.taxCollectorProspecting = taxCollectorProspecting;
        this.taxCollectorWisdom = taxCollectorWisdom;
        this.maxTaxCollectors = maxTaxCollectors;
        this.spells = spells;
        this.creationDate = creationDate;
    }

    public Guild(int id, int serverId, String name, GuildEmblem emblem, @Positive int level, @NonNegative long experience, @NonNegative int boostPoints, @NonNegative int taxCollectorPods, @NonNegative int taxCollectorProspecting, @NonNegative int taxCollectorWisdom, @NonNegative int maxTaxCollectors, Map<Integer, Integer> spells) {
        this(id, serverId, name, emblem, level, experience, boostPoints, taxCollectorPods, taxCollectorProspecting, taxCollectorWisdom, maxTaxCollectors, spells, Instant.now());
    }

    /**
     * Create a guild entity used as primary key for repository operations
     *
     * @param id The guild id
     */
    public Guild(int id) {
        this(id, 0, "", new GuildEmblem(0, 0, 0, 0), 1, 0, 0, 0, 0, 0, 0, new HashMap<>());
    }

    public int id() {
        return id;
    }

    public int serverId() {
        return serverId;
    }

    public String name() {
        return name;
    }

    public GuildEmblem emblem() {
        return emblem;
    }

    public @Positive int level() {
        return level;
    }

    public void setLevel(@Positive int level) {
        this.level = level;
    }

    public @NonNegative long experience() {
        return experience;
    }

    public void setExperience(@NonNegative long experience) {
        this.experience = experience;
    }

    /**
     * Remaining points to spend on tax collector boosts
     */
    public @NonNegative int boostPoints() {
        return boostPoints;
    }

    public void setBoostPoints(@NonNegative int boostPoints) {
        this.boostPoints = boostPoints;
    }

    public @NonNegative int taxCollectorPods() {
        return taxCollectorPods;
    }

    public void setTaxCollectorPods(@NonNegative int taxCollectorPods) {
        this.taxCollectorPods = taxCollectorPods;
    }

    public @NonNegative int taxCollectorProspecting() {
        return taxCollectorProspecting;
    }

    public void setTaxCollectorProspecting(@NonNegative int taxCollectorProspecting) {
        this.taxCollectorProspecting = taxCollectorProspecting;
    }

    public @NonNegative int taxCollectorWisdom() {
        return taxCollectorWisdom;
    }

    public void setTaxCollectorWisdom(@NonNegative int taxCollectorWisdom) {
        this.taxCollectorWisdom = taxCollectorWisdom;
    }

    public @NonNegative int maxTaxCollectors() {
        return maxTaxCollectors;
    }

    public void setMaxTaxCollectors(@NonNegative int maxTaxCollectors) {
        this.maxTaxCollectors = maxTaxCollectors;
    }

    /**
     * Tax collector spells level, indexed by the spell id
     * The returned map is mutable
     */
    public Map<Integer, Integer> spells() {
        return spells;
    }

    /**
     * The creation date of the guild
     */
    public Instant creationDate() {
        return creationDate;
    }

    /**
     * Create a new guild entity with the generated id
     */
    public Guild withId(int newId) {
        return new Guild(newId, serverId, name, emblem, level, experience, boostPoints, taxCollectorPods, taxCollectorProspecting, taxCollectorWisdom, maxTaxCollectors, spells, creationDate);
    }
}
