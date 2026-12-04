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
import fr.quatrevieux.araknemu.game.exploration.map.cell.ExplorationMapCell;
import fr.quatrevieux.araknemu.game.monster.aggression.MonsterAggressionService;

/**
 * Stop the player when he enters the aggression area of a monster group
 * The fight is started at the end of the move by {@link fr.quatrevieux.araknemu.game.listener.map.monster.LaunchAggressiveMonsterFight}
 */
public final class StopOnAggressiveMonsters implements PathValidator {
    private final MonsterAggressionService service;

    public StopOnAggressiveMonsters(MonsterAggressionService service) {
        this.service = service;
    }

    @Override
    public Path<ExplorationMapCell> validate(Move move, Path<ExplorationMapCell> path) {
        for (int step = 1; step < path.size(); step++) {
            if (service.aggressor(move.performer(), path.get(step).cell()) != null) {
                return path.truncate(step + 1);
            }
        }

        return path;
    }
}
