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

package fr.quatrevieux.araknemu.game.fight.challenge.rule;

import fr.quatrevieux.araknemu.game.fight.challenge.ChallengeRule;
import fr.quatrevieux.araknemu.game.fight.challenge.FightChallenge;
import fr.quatrevieux.araknemu.game.fight.turn.FightTurn;

/**
 * Characters must use all their movement points (challenge "Nomade") or action points (challenge "Pétulant") each turn
 */
public final class UseAllPoints implements ChallengeRule {
    private final boolean movement;

    /**
     * @param movement true to check the movement points, false for the action points
     */
    public UseAllPoints(boolean movement) {
        this.movement = movement;
    }

    @Override
    public void onTurnTerminated(FightChallenge challenge, FightTurn turn) {
        if (!challenge.challenges().isCharacter(turn.fighter())) {
            return;
        }

        final int remaining = movement ? turn.points().movementPoints() : turn.points().actionPoints();

        if (remaining > 0) {
            challenge.fail(turn.fighter());
        }
    }
}
