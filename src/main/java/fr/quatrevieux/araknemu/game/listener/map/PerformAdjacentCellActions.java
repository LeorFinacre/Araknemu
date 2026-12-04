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

package fr.quatrevieux.araknemu.game.listener.map;

import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.game.exploration.interaction.event.PlayerMoveFinished;
import fr.quatrevieux.araknemu.game.exploration.map.cell.Adjacency;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.AdjacentCellAction;

import java.util.Collection;

/**
 * Perform actions of the cells next to the cell where the player has stopped
 * The action is performed only once the move is finished
 */
public final class PerformAdjacentCellActions implements Listener<PlayerMoveFinished> {
    private final Collection<AdjacentCellAction> actions;

    public PerformAdjacentCellActions(Collection<AdjacentCellAction> actions) {
        this.actions = actions;
    }

    @Override
    public void on(PlayerMoveFinished event) {
        for (AdjacentCellAction action : actions) {
            if (Adjacency.adjacent(event.cell(), action.cell())) {
                action.perform(event.player());
            }
        }
    }

    @Override
    public Class<PlayerMoveFinished> event() {
        return PlayerMoveFinished.class;
    }
}
