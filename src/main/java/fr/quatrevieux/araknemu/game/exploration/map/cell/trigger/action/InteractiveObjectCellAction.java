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
 * Cell action performed when the player uses the interactive object placed on the cell (like a lever)
 *
 * The client moves the player next to the object, and then uses the skill of the object :
 * the action is performed by the skill (see {@link fr.quatrevieux.araknemu.game.exploration.interactive.skill.ActivateObject})
 *
 * Note: the action cell is not changed to a trigger cell, so walking on it does not perform the action
 */
public interface InteractiveObjectCellAction extends CellAction {
}
