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

import fr.quatrevieux.araknemu.game.condition.PlayerCondition;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import org.checkerframework.checker.index.qual.NonNegative;

/**
 * Cell action performed only when the player checks the conditions of the trigger (MAP_TRIGGER.CONDITIONS)
 * Like a teleport only usable by a ghost : "Pf=1"
 */
public final class ConditionalCellAction implements CellAction {
    private final CellAction action;
    private final PlayerCondition condition;

    public ConditionalCellAction(CellAction action, PlayerCondition condition) {
        this.action = action;
        this.condition = condition;
    }

    @Override
    public void perform(ExplorationPlayer player) {
        if (condition.check(player.player())) {
            action.perform(player);
        }
    }

    @Override
    public @NonNegative int cell() {
        return action.cell();
    }

    /**
     * Get the action performed when the conditions are checked
     */
    public CellAction action() {
        return action;
    }
}
