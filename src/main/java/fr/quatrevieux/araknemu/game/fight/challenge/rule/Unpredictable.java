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
import fr.quatrevieux.araknemu.game.fight.challenge.FightChallenges;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.fight.turn.FightTurn;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.List;
import java.util.Random;

/**
 * Challenge "Imprévisible" : all the attacks must be done on the target, which is designated at each new turn of a character
 */
public final class Unpredictable implements ChallengeRule {
    private Random random = new Random();

    @Override
    public @Nullable Fighter target(FightChallenges challenges, Random random) {
        this.random = random;

        return randomEnemy(challenges);
    }

    @Override
    public void onTurnStarted(FightChallenge challenge, FightTurn turn) {
        if (challenge.challenges().isCharacter(turn.fighter())) {
            challenge.designate(randomEnemy(challenge.challenges()));
        }
    }

    @Override
    public void onLifeChanged(FightChallenge challenge, Fighter fighter, Fighter caster, int value) {
        if (value < 0 && fighter != challenge.target() && Attacks.isAttack(challenge, fighter, caster)) {
            challenge.fail(caster);
        }
    }

    private @Nullable Fighter randomEnemy(FightChallenges challenges) {
        final List<Fighter> enemies = challenges.aliveEnemies();

        return enemies.isEmpty() ? null : enemies.get(random.nextInt(enemies.size()));
    }
}
