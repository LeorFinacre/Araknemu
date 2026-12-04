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

package fr.quatrevieux.araknemu.data.living.repository.account;

import fr.quatrevieux.araknemu.core.dbal.repository.MutableRepository;
import fr.quatrevieux.araknemu.data.living.entity.account.AccountContact;

import java.util.Collection;

/**
 * Repository for {@link AccountContact}
 *
 * The {@link MutableRepository#add(Object)} method will replace the contact if it already exists (i.e. change its type)
 */
public interface AccountContactRepository extends MutableRepository<AccountContact> {
    /**
     * Get all contacts (friends and enemies) of an account on the given server
     *
     * @param accountId The owner account id
     * @param serverId The game server id
     */
    public Collection<AccountContact> byAccount(int accountId, int serverId);
}
