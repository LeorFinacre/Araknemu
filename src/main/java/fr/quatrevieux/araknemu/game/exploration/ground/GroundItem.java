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

package fr.quatrevieux.araknemu.game.exploration.ground;

import fr.quatrevieux.araknemu.game.exploration.map.cell.ExplorationMapCell;
import fr.quatrevieux.araknemu.game.item.Item;
import org.checkerframework.checker.index.qual.Positive;

/**
 * A stack of items dropped on a cell of a map
 */
public final class GroundItem {
    private final Item item;
    private final @Positive int quantity;
    private final ExplorationMapCell cell;

    public GroundItem(Item item, @Positive int quantity, ExplorationMapCell cell) {
        this.item = item;
        this.quantity = quantity;
        this.cell = cell;
    }

    /**
     * The dropped item
     */
    public Item item() {
        return item;
    }

    /**
     * The quantity of items in the stack
     */
    public @Positive int quantity() {
        return quantity;
    }

    /**
     * The cell where the item is dropped
     */
    public ExplorationMapCell cell() {
        return cell;
    }
}
