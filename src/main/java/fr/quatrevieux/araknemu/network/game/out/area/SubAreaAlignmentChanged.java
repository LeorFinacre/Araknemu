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

package fr.quatrevieux.araknemu.network.game.out.area;

import fr.quatrevieux.araknemu.game.exploration.area.ExplorationSubArea;

/**
 * The alignment of a subarea has changed (a prism has been placed or removed)
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Subareas.as#L33
 *
 * @param subArea The changed subarea. Its current alignment is sent.
 * @param silent If true, the client only updates its data, without displaying the message on the PvP channel
 */
public record SubAreaAlignmentChanged(ExplorationSubArea subArea, boolean silent) {
    @Override
    public String toString() {
        return "am" + subArea.id() + "|" + subArea.alignment().id() + "|" + (silent ? "1" : "0");
    }
}
