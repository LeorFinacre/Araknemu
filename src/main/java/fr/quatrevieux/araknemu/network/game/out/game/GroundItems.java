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

package fr.quatrevieux.araknemu.network.game.out.game;

import fr.quatrevieux.araknemu.game.exploration.ground.GroundItem;

import java.util.Collection;
import java.util.Collections;
import java.util.StringJoiner;

/**
 * Display or remove items dropped on the cells of the map
 *
 * Format: GDO+[cell];[item template id];0|... for add, or GDO-[cell] for remove
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Game.as#L988
 */
public final class GroundItems {
    private final String data;

    private GroundItems(String data) {
        this.data = data;
    }

    @Override
    public String toString() {
        return "GDO" + data;
    }

    /**
     * Display the given items on their cells
     */
    public static GroundItems add(Collection<GroundItem> items) {
        final StringJoiner joiner = new StringJoiner("|", "+", "");

        for (GroundItem item : items) {
            // The last parameter is the display type : 0 for a simple item
            joiner.add(item.cell().id() + ";" + item.item().template().id() + ";0");
        }

        return new GroundItems(joiner.toString());
    }

    /**
     * Display the given item on its cell
     */
    public static GroundItems add(GroundItem item) {
        return add(Collections.singleton(item));
    }

    /**
     * Remove the item displayed on the cell
     *
     * @param cellId The cell id
     */
    public static GroundItems remove(int cellId) {
        return new GroundItems("-" + cellId);
    }
}
