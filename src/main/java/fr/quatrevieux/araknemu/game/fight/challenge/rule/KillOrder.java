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

/**
 * Enemies must be killed by ascending (challenge "Cruel") or descending (challenge "Ordonné") level order
 */
public final class KillOrder implements ChallengeRule {
    private final boolean ascending;

    /**
     * @param ascending true to kill the lowest level enemies first, false to kill the highest level first
     */
    public KillOrder(boolean ascending) {
        this.ascending = ascending;
    }

    /**
     * The challenge can be drawn only if the enemies have different levels
     */
    @Override
    public boolean eligible(FightChallenges challenges) {
        return challenges.enemies().stream().mapToInt(Fighter::level).distinct().count() >= 2;
    }

    @Override
    public void onFighterDie(FightChallenge challenge, Fighter fighter, Fighter killer) {
        if (!challenge.challenges().isEnemy(fighter)) {
            return;
        }

        for (Fighter other : challenge.challenges().aliveEnemies()) {
            if (ascending ? other.level() < fighter.level() : other.level() > fighter.level()) {
                challenge.fail(killer);
                return;
            }
        }
    }
}
