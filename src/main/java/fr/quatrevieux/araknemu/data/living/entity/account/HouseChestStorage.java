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

package fr.quatrevieux.araknemu.data.living.entity.account;

import fr.quatrevieux.araknemu.data.living.entity.WalletEntity;
import org.checkerframework.checker.index.qual.NonNegative;

/**
 * State of a house chest on a server: stored kamas and lock code
 * The stored items are saved in {@link HouseChestItem}
 */
public final class HouseChestStorage implements WalletEntity {
    private final int chestId;
    private final int serverId;
    private @NonNegative long kamas;
    private String lockCode;

    public HouseChestStorage(int chestId, int serverId, @NonNegative long kamas, String lockCode) {
        this.chestId = chestId;
        this.serverId = serverId;
        this.kamas = kamas;
        this.lockCode = lockCode;
    }

    /**
     * The chest id
     * Part of the primary key
     */
    public int chestId() {
        return chestId;
    }

    /**
     * Part of the primary key
     */
    public int serverId() {
        return serverId;
    }

    @Override
    public @NonNegative long kamas() {
        return kamas;
    }

    @Override
    public void setKamas(@NonNegative long kamas) {
        this.kamas = kamas;
    }

    /**
     * The lock code of the chest
     * An empty string means that the chest is not locked
     */
    public String lockCode() {
        return lockCode;
    }

    public void setLockCode(String lockCode) {
        this.lockCode = lockCode;
    }
}
