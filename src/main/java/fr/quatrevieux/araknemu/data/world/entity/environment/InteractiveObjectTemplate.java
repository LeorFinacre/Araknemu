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

package fr.quatrevieux.araknemu.data.world.entity.environment;

import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.dataflow.qual.Pure;

/**
 * Template of an interactive object (i.e. a well, a zaap, a lever...)
 * The template is identified by the layer 2 graphic id of the object on the map cell
 */
public final class InteractiveObjectTemplate {
    private final @NonNegative int id;
    private final String name;
    private final int[] skills;
    private final @NonNegative int duration;
    private final @NonNegative int respawn;
    private final @NonNegative int respawnMax;
    private final int animation;

    public InteractiveObjectTemplate(@NonNegative int id, String name, int[] skills, @NonNegative int duration, @NonNegative int respawn, int animation) {
        this(id, name, skills, duration, respawn, respawn, animation);
    }

    public InteractiveObjectTemplate(@NonNegative int id, String name, int[] skills, @NonNegative int duration, @NonNegative int respawn, @NonNegative int respawnMax, int animation) {
        this.id = id;
        this.name = name;
        this.skills = skills;
        this.duration = duration;
        this.respawn = respawn;
        this.respawnMax = Math.max(respawn, respawnMax);
        this.animation = animation;
    }

    /**
     * The layer 2 graphic id of the object
     * This id is used as primary key
     */
    @Pure
    public @NonNegative int id() {
        return id;
    }

    /**
     * The object name. Used only for documentation purpose
     */
    @Pure
    public String name() {
        return name;
    }

    /**
     * List of skills ids which can be used on the object
     */
    @Pure
    public int[] skills() {
        return skills;
    }

    /**
     * Duration of the use action in milliseconds
     */
    @Pure
    public @NonNegative int duration() {
        return duration;
    }

    /**
     * Delay in milliseconds before the object becomes available again after its use
     */
    @Pure
    public @NonNegative int respawn() {
        return respawn;
    }

    /**
     * Maximal delay in milliseconds before the object becomes available again after its use
     * The real delay is a random value between {@link InteractiveObjectTemplate#respawn()} and this value
     * Equals to the respawn delay if the delay is fixed
     */
    @Pure
    public @NonNegative int respawnMax() {
        return respawnMax;
    }

    /**
     * The animation id played by the player during the use action
     */
    @Pure
    public int animation() {
        return animation;
    }
}
