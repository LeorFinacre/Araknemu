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
import fr.quatrevieux.araknemu.game.exploration.creature.Operation;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.move.Move;
import fr.quatrevieux.araknemu.game.exploration.map.cell.ExplorationMapCell;
import fr.quatrevieux.araknemu.game.monster.group.MonsterGroup;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Stop the move on the cell before a monster group, and start the fight with the group on arrival
 * So the player is not displayed on the monsters, and the fight flags are not on the same cell
 */
public final class StopBeforeMonsterGroup implements PathValidator {
    @Override
    public Path<ExplorationMapCell> validate(Move move, Path<ExplorationMapCell> path) {
        if (path.size() < 2) {
            return path;
        }

        final ExplorationMapCell target = path.target();
        final MonsterGroup group = groupOn(target);

        if (group == null) {
            return path;
        }

        move.onArrival(() -> {
            // The group may have moved, or may be already in fight with another player
            if (groupOn(target) == group) {
                group.startFight(move.performer());
            }
        });

        return path.truncate(path.size() - 1);
    }

    private static @Nullable MonsterGroup groupOn(ExplorationMapCell cell) {
        return cell.apply(new Operation<MonsterGroup>() {
            @Override
            public MonsterGroup onMonsterGroup(MonsterGroup monsterGroup) {
                return monsterGroup;
            }
        });
    }
}
