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

package fr.quatrevieux.araknemu.game.monster.archmonster;

import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.common.value.qual.IntRange;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Handle the archmonsters spawn
 *
 * Only one archmonster of each species can be alive on the server.
 * The wanted monsters (like Fouduglen) follow the same rules.
 * When it's available, it has a chance to replace a normal monster when a group which can contain it is generated.
 * When it's killed without capture, it's immediately available.
 * When it's captured, its spawn is blocked for a random delay.
 *
 * Note: the state is not persisted, so all archmonsters are available after a server restart
 */
public final class ArchmonsterService {
    private final @IntRange(from = 0, to = 100) int chance;
    private final Duration minRespawnDelay;
    private final Duration maxRespawnDelay;

    private final Set<Integer> alive = ConcurrentHashMap.newKeySet();
    private final Map<Integer, Instant> blockedUntil = new ConcurrentHashMap<>();

    /**
     * @param chance The chance, in percent, that an available archmonster replaces a monster when a group is generated
     * @param minRespawnDelay The minimum respawn delay after a capture
     * @param maxRespawnDelay The maximum respawn delay after a capture
     */
    public ArchmonsterService(@IntRange(from = 0, to = 100) int chance, Duration minRespawnDelay, Duration maxRespawnDelay) {
        this.chance = chance;
        this.minRespawnDelay = minRespawnDelay;
        this.maxRespawnDelay = maxRespawnDelay.compareTo(minRespawnDelay) < 0 ? minRespawnDelay : maxRespawnDelay;
    }

    /**
     * The chance, in percent, that an available archmonster replaces a monster when a group is generated
     */
    public @IntRange(from = 0, to = 100) int chance() {
        return chance;
    }

    /**
     * Check if the archmonster can spawn : it is not alive, and its respawn delay is elapsed
     *
     * @param monsterId The archmonster id
     */
    public boolean available(int monsterId) {
        if (alive.contains(monsterId)) {
            return false;
        }

        final Instant until = blockedUntil.get(monsterId);

        return until == null || !until.isAfter(Instant.now());
    }

    /**
     * Reserve the archmonster for a new group
     * This method must be called before adding the archmonster to a group
     *
     * @param monsterId The archmonster id
     *
     * @return true if the archmonster can be added to the group, false if it's not available
     */
    public boolean spawn(int monsterId) {
        if (!available(monsterId)) {
            return false;
        }

        blockedUntil.remove(monsterId);

        return alive.add(monsterId);
    }

    /**
     * The archmonster has left the world without being captured (i.e. killed)
     * It becomes immediately available
     *
     * @param monsterId The archmonster id
     */
    public void release(int monsterId) {
        alive.remove(monsterId);
    }

    /**
     * The archmonster has been captured : its respawn is blocked for a random delay
     *
     * @param monsterId The archmonster id
     */
    public void capture(int monsterId) {
        final long min = minRespawnDelay.getSeconds();
        final long max = maxRespawnDelay.getSeconds();
        final long delay = max > min ? ThreadLocalRandom.current().nextLong(min, max + 1) : min;

        blockedUntil.put(monsterId, Instant.now().plusSeconds(delay));
        alive.remove(monsterId);
    }

    /**
     * Get the number of alive archmonsters
     */
    public @NonNegative int aliveCount() {
        return alive.size();
    }
}
