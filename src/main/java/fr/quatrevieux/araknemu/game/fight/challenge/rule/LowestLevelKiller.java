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
 * The lowest level character must kill all the enemies
 * Challenges "Les petits d'abord" and "Les mules d'abord" (only when the team has a mule)
 */
public final class LowestLevelKiller implements ChallengeRule {
    private final boolean requireMule;

    /**
     * @param requireMule true if the challenge is eligible only when the team has a mule
     */
    public LowestLevelKiller(boolean requireMule) {
        this.requireMule = requireMule;
    }

    @Override
    public boolean eligible(FightChallenges challenges) {
        return !requireMule || challenges.hasMule();
    }

    @Override
    public void onFighterDie(FightChallenge challenge, Fighter fighter, Fighter killer) {
        final FightChallenges challenges = challenge.challenges();

        if (!challenges.isEnemy(fighter)) {
            return;
        }

        final Fighter owner = challenges.owner(killer);
        final int lowestLevel = challenges.characters().stream().mapToInt(Fighter::level).min().orElse(0);

        if (!challenges.isCharacter(owner) || owner.level() != lowestLevel) {
            challenge.fail(owner);
        }
    }
}
