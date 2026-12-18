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

import fr.arakne.utils.value.constant.Gender;
import fr.quatrevieux.araknemu.game.fight.challenge.ChallengeRule;
import fr.quatrevieux.araknemu.game.fight.challenge.FightChallenge;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;

/**
 * Only the characters of the given gender can kill the enemies
 * Challenges "Ni pioutes ni soumises" (female killers) and "Ni pious ni soumis" (male killers)
 */
public final class KillerGender implements ChallengeRule {
    private final Gender gender;

    /**
     * @param gender The gender of the characters allowed to kill
     */
    public KillerGender(Gender gender) {
        this.gender = gender;
    }

    @Override
    public void onFighterDie(FightChallenge challenge, Fighter fighter, Fighter killer) {
        if (!challenge.challenges().isEnemy(fighter)) {
            return;
        }

        final Fighter owner = challenge.challenges().owner(killer);

        if (challenge.challenges().isCharacter(owner) && ((PlayerFighter) owner).player().spriteInfo().gender() != gender) {
            challenge.fail(owner);
        }
    }
}
