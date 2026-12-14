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

package fr.quatrevieux.araknemu.network.game.out.spell;

/**
 * Open or close the spell forget dialog
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Spells.as#L77
 */
public final class SpellForgetDialog {
    private final boolean open;

    private SpellForgetDialog(boolean open) {
        this.open = open;
    }

    @Override
    public String toString() {
        return "SF" + (open ? "+" : "-");
    }

    /**
     * Open the spell forget dialog
     */
    public static SpellForgetDialog open() {
        return new SpellForgetDialog(true);
    }

    /**
     * Close the spell forget dialog
     */
    public static SpellForgetDialog close() {
        return new SpellForgetDialog(false);
    }
}
