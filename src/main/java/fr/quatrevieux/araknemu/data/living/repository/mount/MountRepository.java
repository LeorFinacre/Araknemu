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

package fr.quatrevieux.araknemu.data.living.repository.mount;

import fr.quatrevieux.araknemu.core.dbal.repository.MutableRepository;
import fr.quatrevieux.araknemu.data.living.entity.mount.Mount;

import java.util.Collection;

/**
 * Repository for the mounts of the players
 */
public interface MountRepository extends MutableRepository<Mount> {
    /**
     * Save all the mount data
     */
    public void save(Mount mount);

    /**
     * Get all the mounts of a player
     *
     * @param serverId The server id
     * @param ownerId The owner player id
     */
    public Collection<Mount> byOwner(int serverId, int ownerId);

    /**
     * Get all the mounts at the given location
     *
     * @param serverId The server id
     * @param location The location. Use constants Mount.LOCATION_*
     */
    public Collection<Mount> byLocation(int serverId, int location);
}
