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

package fr.quatrevieux.araknemu.game.player.energy;

import fr.quatrevieux.araknemu.data.living.entity.player.Player;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.time.Instant;

/**
 * Energy points of a player
 *
 * When the energy reaches 0 (i.e. when a fight is lost), the player becomes a tomb.
 * The tomb can free its soul to become a ghost, which can be resurrected by a phoenix statue.
 * A player which is disconnected without energy is a ghost when he comes back.
 */
public final class PlayerEnergy {
    private final Player entity;
    private State state;

    public PlayerEnergy(Player entity) {
        this.entity = entity;
        this.state = entity.energy() > 0 ? State.ALIVE : State.GHOST;
    }

    /**
     * Current energy points
     */
    public @NonNegative int current() {
        return entity.energy();
    }

    /**
     * Maximum energy points
     */
    public @NonNegative int max() {
        return Player.MAX_ENERGY;
    }

    /**
     * The current state of the player
     */
    public State state() {
        return state;
    }

    /**
     * Check if the player is alive (i.e. is not a tomb or a ghost)
     */
    public boolean alive() {
        return state == State.ALIVE;
    }

    /**
     * Check if the player is a tomb (i.e. he has just lost all his energy)
     */
    public boolean tomb() {
        return state == State.TOMB;
    }

    /**
     * Check if the player is a ghost
     */
    public boolean ghost() {
        return state == State.GHOST;
    }

    /**
     * Add energy points, without exceeding the maximum
     * Nothing is done if the player is not alive
     *
     * @param points Points to add
     *
     * @return The points really added
     */
    public @NonNegative int add(@NonNegative int points) {
        if (!alive()) {
            return 0;
        }

        final int added = Math.max(Math.min(points, max() - current()), 0);

        entity.setEnergy(current() + added);

        return added;
    }

    /**
     * Remove energy points
     * If the energy reaches 0, the player becomes a tomb
     * Nothing is done if the player is not alive
     *
     * @param points Points to remove
     *
     * @return The points really removed
     */
    public @NonNegative int remove(@NonNegative int points) {
        if (!alive()) {
            return 0;
        }

        final int removed = Math.min(points, current());

        entity.setEnergy(Math.max(current() - removed, 0));

        if (current() == 0) {
            state = State.TOMB;
        }

        return removed;
    }

    /**
     * Transform the tomb into a ghost
     *
     * @return false if the player is not a tomb
     */
    public boolean freeSoul() {
        if (state != State.TOMB) {
            return false;
        }

        state = State.GHOST;

        return true;
    }

    /**
     * Resurrect the player
     *
     * @param energy The new energy of the player
     *
     * @return false if the player is already alive
     */
    public boolean resurrect(@Positive int energy) {
        if (alive()) {
            return false;
        }

        entity.setEnergy(Math.min(energy, max()));
        state = State.ALIVE;

        return true;
    }

    /**
     * The instant of the last disconnection, if the offline recovery is not yet applied
     */
    public @Nullable Instant offlineSince() {
        return entity.offlineSince();
    }

    /**
     * Define the instant of the disconnection, or null when the offline recovery is applied
     */
    public void setOfflineSince(@Nullable Instant offlineSince) {
        entity.setOfflineSince(offlineSince);
    }

    public static enum State {
        /**
         * The player has energy
         */
        ALIVE,

        /**
         * The player has just lost all his energy
         */
        TOMB,

        /**
         * The player has freed his soul, and must find a phoenix statue
         */
        GHOST,
    }
}
