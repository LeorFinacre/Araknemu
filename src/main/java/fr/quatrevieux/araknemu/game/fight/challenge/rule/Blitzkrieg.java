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

import java.util.HashSet;
import java.util.Set;

/**
 * An attacked enemy must be killed before the start of its turn (challenge "Blitzkrieg")
 */
public final class Blitzkrieg implements ChallengeRule {
    private final Set<Fighter> attacked = new HashSet<>();

    @Override
    public void onLifeChanged(FightChallenge challenge, Fighter fighter, Fighter caster, int value) {
        if (value < 0 && Attacks.isAttack(challenge, fighter, caster)) {
            attacked.add(fighter);
        }
    }

    @Override
    public void onTurnStarted(FightChallenge challenge, FightTurn turn) {
        if (attacked.contains(turn.fighter())) {
            challenge.fail(null);
        }
    }

    @Override
    public void onFighterDie(FightChallenge challenge, Fighter fighter, Fighter killer) {
        attacked.remove(fighter);
    }
}
