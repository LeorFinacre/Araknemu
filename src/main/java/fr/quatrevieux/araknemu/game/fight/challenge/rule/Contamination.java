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
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.fight.turn.FightTurn;

import java.util.HashMap;
import java.util.Map;

/**
 * Challenge "Contamination" : when an ally loses life points, the team has 3 turns of this ally to kill it
 * The challenge fails at the start of the third turn of the contaminated ally if it is still alive
 */
public final class Contamination implements ChallengeRule {
    /**
     * Number of turns of the contaminated ally before the challenge fails
     */
    public static final int TURNS = 3;

    private final Map<Fighter, Integer> contaminated = new HashMap<>();

    @Override
    public void onLifeChanged(FightChallenge challenge, Fighter fighter, Fighter caster, int value) {
        if (value < 0 && !fighter.dead() && challenge.challenges().isAlly(fighter)) {
            contaminated.putIfAbsent(fighter, TURNS);
        }
    }

    @Override
    public void onTurnStarted(FightChallenge challenge, FightTurn turn) {
        final Fighter fighter = turn.fighter();
        final Integer remaining = contaminated.get(fighter);

        if (remaining == null) {
            return;
        }

        if (remaining <= 1) {
            challenge.fail(fighter);
        } else {
            contaminated.put(fighter, remaining - 1);
        }
    }

    @Override
    public void onFighterDie(FightChallenge challenge, Fighter fighter, Fighter killer) {
        contaminated.remove(fighter);
    }
}
