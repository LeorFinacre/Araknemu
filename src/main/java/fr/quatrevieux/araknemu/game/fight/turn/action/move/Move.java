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
 * Copyright (c) 2017-2020 Vincent Quatrevieux
 */

package fr.quatrevieux.araknemu.game.fight.turn.action.move;

import fr.arakne.utils.maps.path.Path;
import fr.quatrevieux.araknemu.game.fight.fighter.PlayableFighter;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.fight.map.FightCell;
import fr.quatrevieux.araknemu.game.fight.turn.Turn;
import fr.quatrevieux.araknemu.game.fight.turn.action.ActionResult;
import fr.quatrevieux.araknemu.game.fight.turn.action.ActionType;
import fr.quatrevieux.araknemu.game.fight.turn.action.FightAction;
import fr.quatrevieux.araknemu.game.fight.turn.action.move.validators.FightPathValidator;
import fr.quatrevieux.araknemu.game.world.creature.Sprite;

import java.time.Duration;

/**
 * Move the fighter
 */
public final class Move implements FightAction {
    /**
     * Duration of one step, in milliseconds
     * Computed from the client speeds (ank.battlefield.mc.Sprite) for a diagonal step of about 30 pixels :
     * walk 0.06 px/ms, run 0.15 px/ms, and run with a mount 0.2 px/ms
     */
    private static final long WALK_STEP_DURATION = 500;
    private static final long RUN_STEP_DURATION = 200;
    private static final long MOUNT_STEP_DURATION = 150;

    private final PlayableFighter fighter;
    private final Path<FightCell> path;
    private final FightPathValidator[] validators;

    public Move(PlayableFighter fighter, Path<FightCell> path, FightPathValidator[] validators) {
        this.fighter = fighter;
        this.path = path;
        this.validators = validators;
    }

    @Override
    public boolean validate(Turn turn) {
        return
            path.size() > 1
            && turn.points().movementPoints() >= path.size() - 1
            && path.stream().skip(1).allMatch(step -> step.cell().walkable() && step.direction().restricted())
        ;
    }

    @Override
    public ActionResult start() {
        MoveResult result = new MoveSuccess(fighter, path);

        for (FightPathValidator validator : validators) {
            result = validator.validate(this, result);

            if (!result.success()) {
                break;
            }
        }

        return result;
    }

    @Override
    public PlayableFighter performer() {
        return fighter;
    }

    @Override
    public ActionType type() {
        return ActionType.MOVE;
    }

    @Override
    public Duration duration() {
        final long steps = path.size() - 1L;

        // Same rule as the client : a player runs when the path (start cell included) has more than 3 cells, the other fighters more than 4
        final int runLimit = fighter.sprite().type() == Sprite.Type.PLAYER ? 3 : 4;

        if (path.size() <= runLimit) {
            return Duration.ofMillis(WALK_STEP_DURATION * steps);
        }

        if (fighter instanceof PlayerFighter playerFighter && playerFighter.player().riding()) {
            return Duration.ofMillis(MOUNT_STEP_DURATION * steps);
        }

        return Duration.ofMillis(RUN_STEP_DURATION * steps);
    }

    @Override
    public String toString() {
        return "Move{size=" + (path.size() - 1) + ", target=" + path.target().id() + '}';
    }
}
