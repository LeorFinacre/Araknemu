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
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObjectService;
import fr.quatrevieux.araknemu.game.exploration.map.cell.ExplorationMapCell;

/**
 * Stop the move on the cell before an interactive object
 *
 * The client sends a path to the object cell when it's walkable (like cereals),
 * but the player must use the object from an adjacent cell
 */
public final class StopBeforeInteractiveObject implements PathValidator {
    private final InteractiveObjectService service;

    public StopBeforeInteractiveObject(InteractiveObjectService service) {
        this.service = service;
    }

    @Override
    public Path<ExplorationMapCell> validate(Move move, Path<ExplorationMapCell> path) {
        if (path.size() < 2) {
            return path;
        }

        final ExplorationMapCell target = path.target();

        if (service.get(target.map(), target.id()) == null) {
            return path;
        }

        return path.truncate(path.size() - 1);
    }
}
