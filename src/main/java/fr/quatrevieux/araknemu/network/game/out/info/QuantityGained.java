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

package fr.quatrevieux.araknemu.network.game.out.info;

/**
 * Display the quantity of collected resources over the sprite
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Infos.as#L284
 */
public final class QuantityGained {
    private final int spriteId;
    private final int quantity;

    public QuantityGained(int spriteId, int quantity) {
        this.spriteId = spriteId;
        this.quantity = quantity;
    }

    @Override
    public String toString() {
        return "IQ" + spriteId + "|" + quantity;
    }
}
