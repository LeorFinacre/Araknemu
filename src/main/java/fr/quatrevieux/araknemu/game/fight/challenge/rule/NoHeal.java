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
 * The team must not heal (challenge "Incurable"),
 * or the characters must not be healed during their own turn (challenge "Abnégation")
 */
public final class NoHeal implements ChallengeRule {
    /**
     * Effects which heal : heal on damage, heal, fixed heal and heal on attack
     */
    private static final int[] HEAL_EFFECTS = {81, 108, 143, 786};

    private final boolean onlyOwnTurn;

    /**
     * @param onlyOwnTurn true to forbid only the heal received by a character during its own turn
     */
    public NoHeal(boolean onlyOwnTurn) {
        this.onlyOwnTurn = onlyOwnTurn;
    }

    /**
     * The challenge can be drawn only if a character can heal
     */
    @Override
    public boolean eligible(FightChallenges challenges) {
        return KnownSpells.hasEffect(challenges, HEAL_EFFECTS);
    }

    @Override
    public void onLifeChanged(FightChallenge challenge, Fighter fighter, Fighter caster, int value) {
        if (value <= 0) {
            return;
        }

        if (!onlyOwnTurn) {
            if (challenge.challenges().isAlly(caster)) {
                challenge.fail(caster);
            }

            return;
        }

        if (challenge.challenges().isCharacter(fighter) && isCurrentFighter(challenge, fighter)) {
            challenge.fail(caster);
        }
    }

    private boolean isCurrentFighter(FightChallenge challenge, Fighter fighter) {
        return challenge.challenges().fight().turnList().current()
            .map(turn -> turn.fighter() == fighter)
            .orElse(false)
        ;
    }
}
