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

import org.checkerframework.checker.index.qual.Positive;

/**
 * Open the dialog for entering a code (i.e. to enter or lock a house)
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Key.as
 */
public final class OpenKeyCode {
    /**
     * Enter the code to unlock
     */
    public static final int TYPE_UNLOCK = 0;

    /**
     * Change the code
     */
    public static final int TYPE_CHANGE = 1;

    private final int type;
    private final @Positive int length;

    /**
     * @param type The dialog type. Must be {@link OpenKeyCode#TYPE_UNLOCK} or {@link OpenKeyCode#TYPE_CHANGE}
     * @param length The number of characters of the code
     */
    public OpenKeyCode(int type, @Positive int length) {
        this.type = type;
        this.length = length;
    }

    @Override
    public String toString() {
        return "KCK" + type + "|" + length;
    }
}
