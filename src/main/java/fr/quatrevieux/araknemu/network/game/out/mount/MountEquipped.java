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

package fr.quatrevieux.araknemu.network.game.out.mount;

import fr.quatrevieux.araknemu.game.mount.GameMount;

/**
 * The player has equipped a mount
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Mount.as#L63
 */
public final class MountEquipped {
    private final GameMount mount;

    public MountEquipped(GameMount mount) {
        this.mount = mount;
    }

    @Override
    public String toString() {
        return "Re+" + MountData.serialize(mount);
    }
}
