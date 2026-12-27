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

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Get the map where a ghost must be teleported when it frees its soul, instead of the nearest cemetery
 * (i.e. the phoenix room of the prison for a prisoner)
 */
@FunctionalInterface
public interface GhostCemetery {
    /**
     * No forced cemetery : the nearest one is always used
     */
    public static final GhostCemetery NONE = player -> null;

    /**
     * Get the cemetery of the ghost
     *
     * @param player The ghost
     *
     * @return The map, or null to use the nearest cemetery
     */
    public @Nullable ExplorationMap cemetery(ExplorationPlayer player);
}
