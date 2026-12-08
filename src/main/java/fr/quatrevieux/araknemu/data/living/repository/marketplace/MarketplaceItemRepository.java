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

package fr.quatrevieux.araknemu.data.living.repository.marketplace;

import fr.quatrevieux.araknemu.core.dbal.repository.MutableRepository;
import fr.quatrevieux.araknemu.data.living.entity.marketplace.MarketplaceItem;

import java.util.Collection;

/**
 * Repository for the items put on sale on the marketplaces
 */
public interface MarketplaceItemRepository extends MutableRepository<MarketplaceItem> {
    /**
     * Get all the items of the server, whatever their state
     */
    public Collection<MarketplaceItem> byServer(int serverId);

    /**
     * Save the state of the item
     */
    public void update(MarketplaceItem item);
}
