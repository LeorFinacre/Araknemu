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

package fr.quatrevieux.araknemu.data.living.repository.player;

import fr.quatrevieux.araknemu.core.dbal.repository.MutableRepository;
import fr.quatrevieux.araknemu.data.living.entity.player.Merchant;

import java.util.Collection;

/**
 * Repository for {@link Merchant}
 */
public interface MerchantRepository extends MutableRepository<Merchant> {
    /**
     * Get all merchants of a map
     *
     * @param serverId The game server id
     * @param mapId The map id
     */
    public Collection<Merchant> byMap(int serverId, int mapId);

    /**
     * Save the earned kamas
     *
     * @throws fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException When the merchant is not found
     */
    public void update(Merchant merchant);

    /**
     * Delete the merchant
     */
    public void delete(Merchant merchant);
}
