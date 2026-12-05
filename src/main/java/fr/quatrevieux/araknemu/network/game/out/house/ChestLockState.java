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

package fr.quatrevieux.araknemu.network.game.out.house;

import fr.quatrevieux.araknemu.game.exploration.house.chest.GameChest;

/**
 * Lock state of a house chest
 * The client uses it to display the "lock" or "unlock" action
 *
 * Format: sX[map id]_[cell id]|[1 if locked, else 0]
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Storages.as#L44
 */
public final class ChestLockState {
    private final GameChest chest;

    public ChestLockState(GameChest chest) {
        this.chest = chest;
    }

    @Override
    public String toString() {
        return "sX" + chest.position().map() + "_" + chest.position().cell() + "|" + (chest.locked() ? "1" : "0");
    }
}
