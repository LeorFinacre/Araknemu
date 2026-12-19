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
 * Copyright (c) 2017-2026 Vincent Quatrevieux
 */

package fr.quatrevieux.araknemu.game.monster.environment;

import fr.arakne.utils.value.helper.RandomUtil;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Monster group which roams between several maps
 *
 * All the positions of a roaming group share a single spawn : the group is only spawned on one map at a time,
 * and a new map is randomly selected among the positions each time the group respawns.
 *
 * @see fr.quatrevieux.araknemu.data.world.entity.monster.MonsterGroupData#roaming()
 */
public final class RoamingMonsterGroup {
    private static final RandomUtil RANDOM = RandomUtil.createShared();

    private final List<LivingMonsterGroupPosition> positions = new ArrayList<>();
    private @Nullable LivingMonsterGroupPosition current;

    /**
     * Add a position (i.e. a map) where the group can spawn
     */
    public synchronized void add(LivingMonsterGroupPosition position) {
        positions.add(position);
    }

    /**
     * Select the first spawn map, if not already selected
     */
    public synchronized void start() {
        if (current == null && !positions.isEmpty()) {
            current = RANDOM.of(positions);
        }
    }

    /**
     * Check if the given position is the current spawn map of the group
     * If no map is selected yet (positions loaded lazily), the given position is selected
     */
    public synchronized boolean active(LivingMonsterGroupPosition position) {
        if (current == null) {
            current = position;
        }

        return current == position;
    }

    /**
     * Select a new random map, and spawn the group on it if the map is loaded
     * If the map is not loaded, the group will be spawned when the map is loaded
     */
    public synchronized void respawn() {
        if (positions.isEmpty()) {
            return;
        }

        final LivingMonsterGroupPosition next = RANDOM.of(positions);

        current = next;
        next.spawnIfLoaded();
    }

    /**
     * Remove a position which cannot be used (e.g. a map without spawn cells)
     * If it was the current spawn map, the group respawns on another map
     */
    public synchronized void remove(LivingMonsterGroupPosition position) {
        positions.remove(position);

        if (current == position) {
            current = null;
            respawn();
        }
    }

    /**
     * Get all the positions of the group
     */
    public synchronized List<LivingMonsterGroupPosition> positions() {
        return new ArrayList<>(positions);
    }
}
