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

package fr.quatrevieux.araknemu.network.game.out.alignment;

/**
 * The specialization of the player has changed : the client updates it and displays a message with its name
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Specialization.as#L32
 *
 * @param specialization The specialization id (key of A.s in the alignment lang file), or 0 for none
 */
public record ChangeSpecialization(int specialization) {
    @Override
    public String toString() {
        return "ZC" + specialization;
    }
}
