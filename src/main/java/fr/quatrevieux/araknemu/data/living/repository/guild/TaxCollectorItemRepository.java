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
import fr.quatrevieux.araknemu.data.living.entity.guild.TaxCollectorItem;

import java.util.Collection;

/**
 * Repository for {@link TaxCollectorItem}
 */
public interface TaxCollectorItemRepository extends MutableRepository<TaxCollectorItem> {
    /**
     * Get all items of the tax collector
     */
    public Collection<TaxCollectorItem> byTaxCollector(TaxCollector taxCollector);

    /**
     * Save the item quantity
     *
     * @throws fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException When the item is not found
     */
    public void update(TaxCollectorItem item);

    /**
     * Delete all items of the tax collector
     */
    public void deleteByTaxCollector(TaxCollector taxCollector);
}
