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
 * Cell action performed when the player clicks on the object placed on the cell (like a pedestal)
 *
 * The client sends a move to the object cell : the move is stopped on the cell before,
 * and the action is performed on arrival (like the monster groups).
 * Moving next to the object without clicking it does not perform the action.
 *
 * Note: the action cell is not changed to a trigger cell, so it keeps its original walkable state
 *
 * @see fr.quatrevieux.araknemu.game.exploration.interaction.action.move.validator.StopBeforeClickableCellAction
 */
public interface ClickableCellAction extends CellAction {
}
