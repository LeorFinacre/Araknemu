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

package fr.quatrevieux.araknemu.network.game.out.mountpark;

import fr.quatrevieux.araknemu.data.living.entity.mountpark.MountParkItem;

import java.util.Collection;
import java.util.Collections;
import java.util.StringJoiner;

/**
 * Display the breeding items placed into the mount park, with their durability
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Game.as#L988
 */
public final class MountParkItems {
    private final String data;

    private MountParkItems(String data) {
        this.data = data;
    }

    @Override
    public String toString() {
        return "GDO" + data;
    }

    /**
     * Display the items on their cells
     */
    public static MountParkItems add(Collection<MountParkItem> items) {
        final StringJoiner joiner = new StringJoiner("|", "+", "");

        for (MountParkItem item : items) {
            // The display type 1 is for the items with durability
            joiner.add(item.cellId() + ";" + item.itemTemplateId() + ";1;" + item.durability() + ";" + item.maxDurability());
        }

        return new MountParkItems(joiner.toString());
    }

    /**
     * Display the item on its cell
     */
    public static MountParkItems add(MountParkItem item) {
        return add(Collections.singleton(item));
    }

    /**
     * Remove the item displayed on the cell
     */
    public static MountParkItems remove(int cellId) {
        return new MountParkItems("-" + cellId);
    }
}
