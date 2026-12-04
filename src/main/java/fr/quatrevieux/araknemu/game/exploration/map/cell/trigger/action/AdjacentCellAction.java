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

package fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action;

/**
 * Cell action performed when a player stops on a cell next to the action cell, instead of on the cell itself
 * This is used for actions on objects which are placed on non-walkable cells (like a pedestal) :
 * the client moves the player in front of the object when it's clicked, and the action is performed at the end of the move
 *
 * Note: the action cell is not changed to a trigger cell, so it keeps its original walkable state
 */
public interface AdjacentCellAction extends CellAction {
}
