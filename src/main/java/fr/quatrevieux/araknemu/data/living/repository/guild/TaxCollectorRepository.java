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

package fr.quatrevieux.araknemu.data.living.repository.guild;

import fr.quatrevieux.araknemu.core.dbal.repository.MutableRepository;
import fr.quatrevieux.araknemu.data.living.entity.guild.TaxCollector;

import java.util.Collection;

/**
 * Repository for {@link TaxCollector}
 */
public interface TaxCollectorRepository extends MutableRepository<TaxCollector> {
    /**
     * Get all tax collectors of the given server
     *
     * @param serverId The game server id
     */
    public Collection<TaxCollector> byServer(int serverId);

    /**
     * Save the collected experience and kamas
     *
     * @param taxCollector The tax collector to save
     *
     * @throws fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException When the tax collector is not found
     */
    public void save(TaxCollector taxCollector);
}
