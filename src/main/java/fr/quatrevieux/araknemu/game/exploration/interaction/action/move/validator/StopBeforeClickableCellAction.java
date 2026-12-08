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

package fr.quatrevieux.araknemu.game.exploration.interaction.action.move.validator;

import fr.arakne.utils.maps.path.Path;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.move.Move;
import fr.quatrevieux.araknemu.game.exploration.map.cell.Adjacency;
import fr.quatrevieux.araknemu.game.exploration.map.cell.ExplorationMapCell;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.MapTriggerService;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.CellAction;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.ClickableCellAction;

/**
 * Stop the move before the clicked object, and perform its action on arrival
 *
 * This validator must be executed before the walkable validation,
 * because the object cell is not walkable and would be removed from the path
 *
 * @see ClickableCellAction
 */
public final class StopBeforeClickableCellAction implements PathValidator {
    private final MapTriggerService service;

    public StopBeforeClickableCellAction(MapTriggerService service) {
        this.service = service;
    }

    @Override
    public Path<ExplorationMapCell> validate(Move move, Path<ExplorationMapCell> path) {
        if (path.size() < 2) {
            return path;
        }

        final ExplorationMapCell target = path.target();

        // Objects are placed on non-walkable cells : avoid loading the actions on standard moves
        if (target.walkable()) {
            return path;
        }

        for (CellAction action : service.forMap(target.map())) {
            if (action instanceof ClickableCellAction && action.cell() == target.id()) {
                move.onArrival(() -> {
                    // The move may have been stopped before (ex: by a monster aggression)
                    if (Adjacency.adjacent(move.performer().cell(), target)) {
                        action.perform(move.performer());
                    }
                });

                return path.truncate(path.size() - 1);
            }
        }

        return path;
    }
}
