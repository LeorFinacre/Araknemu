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
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.List;
import java.util.Random;

/**
 * The designated enemy must be killed first (challenge "Désigné volontaire") or last (challenge "Sursis")
 */
public final class KillTarget implements ChallengeRule {
    private final boolean first;

    /**
     * @param first true if the target must be killed first, false if it must be killed last
     */
    public KillTarget(boolean first) {
        this.first = first;
    }

    @Override
    public @Nullable Fighter target(FightChallenges challenges, Random random) {
        final List<Fighter> enemies = challenges.aliveEnemies();

        return enemies.isEmpty() ? null : enemies.get(random.nextInt(enemies.size()));
    }

    @Override
    public void onFighterDie(FightChallenge challenge, Fighter fighter, Fighter killer) {
        if (!challenge.challenges().isEnemy(fighter)) {
            return;
        }

        final boolean isTarget = fighter == challenge.target();

        if (first) {
            if (isTarget) {
                challenge.succeed();
            } else {
                challenge.fail(killer);
            }
        } else if (isTarget && !challenge.challenges().aliveEnemies().isEmpty()) {
            challenge.fail(killer);
        }
    }
}
