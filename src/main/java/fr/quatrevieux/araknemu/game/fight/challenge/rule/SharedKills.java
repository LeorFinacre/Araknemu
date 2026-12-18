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

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Each character must kill at least one enemy, and / or an enemy must be attacked by only one character
 * Challenges "Partage", "Duel" and "Chacun son monstre"
 */
public final class SharedKills implements ChallengeRule {
    private final boolean everyoneKills;
    private final boolean exclusiveAttacks;

    private final Set<Fighter> killers = new HashSet<>();
    private final Map<Fighter, Fighter> attackers = new HashMap<>();

    /**
     * @param everyoneKills true if each character must kill at least one enemy
     * @param exclusiveAttacks true if an enemy can be attacked by only one character
     */
    public SharedKills(boolean everyoneKills, boolean exclusiveAttacks) {
        this.everyoneKills = everyoneKills;
        this.exclusiveAttacks = exclusiveAttacks;
    }

    @Override
    public void onLifeChanged(FightChallenge challenge, Fighter fighter, Fighter caster, int value) {
        if (!exclusiveAttacks || value >= 0 || !Attacks.isAttack(challenge, fighter, caster)) {
            return;
        }

        final Fighter owner = challenge.challenges().owner(caster);
        final Fighter previous = attackers.putIfAbsent(fighter, owner);

        if (previous != null && previous != owner) {
            challenge.fail(owner);
        }
    }

    @Override
    public void onFighterDie(FightChallenge challenge, Fighter fighter, Fighter killer) {
        final FightChallenges challenges = challenge.challenges();

        if (!everyoneKills || !challenges.isEnemy(fighter)) {
            return;
        }

        killers.add(challenges.owner(killer));

        if (missingKillers(challenges) > challenges.aliveEnemies().size()) {
            challenge.fail(null);
        }
    }

    @Override
    public boolean succeeded(FightChallenge challenge) {
        return !everyoneKills || missingKillers(challenge.challenges()) == 0;
    }

    private long missingKillers(FightChallenges challenges) {
        return challenges.characters().stream().filter(character -> !killers.contains(character)).count();
    }
}
