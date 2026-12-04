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

import fr.arakne.utils.maps.constant.Direction;
import fr.quatrevieux.araknemu.data.value.Position;
import org.checkerframework.checker.index.qual.NonNegative;

import java.time.Instant;

/**
 * Tax collector hired by a guild and placed on a map
 */
public final class TaxCollector {
    private final int id;
    private final int serverId;
    private final int guildId;
    private final Position position;
    private final Direction orientation;
    private final @NonNegative int firstName;
    private final @NonNegative int lastName;
    private final int hirerId;
    private final Instant hireDate;
    private @NonNegative long experience;
    private @NonNegative long kamas;

    /**
     * @param id The tax collector id
     * @param serverId The game server id
     * @param guildId The owner guild id
     * @param position The tax collector position
     * @param orientation The sprite orientation
     * @param firstName The first name id, as defined in client lang file
     * @param lastName The last name id, as defined in client lang file
     * @param hirerId The character id who has hired the tax collector
     * @param hireDate The hire date
     * @param experience The collected experience, given to the guild on harvest
     * @param kamas The collected kamas
     */
    public TaxCollector(int id, int serverId, int guildId, Position position, Direction orientation, @NonNegative int firstName, @NonNegative int lastName, int hirerId, Instant hireDate, @NonNegative long experience, @NonNegative long kamas) {
        this.id = id;
        this.serverId = serverId;
        this.guildId = guildId;
        this.position = position;
        this.orientation = orientation;
        this.firstName = firstName;
        this.lastName = lastName;
        this.hirerId = hirerId;
        this.hireDate = hireDate;
        this.experience = experience;
        this.kamas = kamas;
    }

    /**
     * Create a new tax collector, without collected experience and kamas
     *
     * @see TaxCollector#TaxCollector(int, int, int, Position, Direction, int, int, int, Instant, long, long)
     */
    public TaxCollector(int id, int serverId, int guildId, Position position, Direction orientation, @NonNegative int firstName, @NonNegative int lastName, int hirerId, Instant hireDate) {
        this(id, serverId, guildId, position, orientation, firstName, lastName, hirerId, hireDate, 0, 0);
    }

    /**
     * Create a tax collector entity used as primary key for repository operations
     *
     * @param id The tax collector id
     */
    public TaxCollector(int id) {
        this(id, 0, 0, new Position(0, 0), Direction.EAST, 0, 0, 0, Instant.EPOCH);
    }

    public int id() {
        return id;
    }

    public int serverId() {
        return serverId;
    }

    public int guildId() {
        return guildId;
    }

    public Position position() {
        return position;
    }

    public Direction orientation() {
        return orientation;
    }

    public @NonNegative int firstName() {
        return firstName;
    }

    public @NonNegative int lastName() {
        return lastName;
    }

    public int hirerId() {
        return hirerId;
    }

    public Instant hireDate() {
        return hireDate;
    }

    public @NonNegative long experience() {
        return experience;
    }

    public void setExperience(@NonNegative long experience) {
        this.experience = experience;
    }

    public @NonNegative long kamas() {
        return kamas;
    }

    public void setKamas(@NonNegative long kamas) {
        this.kamas = kamas;
    }

    /**
     * Get a copy of the entity with a new id
     * Used by the repository after insertion
     *
     * @param newId The generated id
     */
    public TaxCollector withId(int newId) {
        return new TaxCollector(newId, serverId, guildId, position, orientation, firstName, lastName, hirerId, hireDate, experience, kamas);
    }
}
