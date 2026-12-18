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

import fr.quatrevieux.araknemu.game.fight.challenge.FightChallenge;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;

/**
 * Utility for the rules on the attacks of the team
 */
final class Attacks {
    private Attacks() {}

    /**
     * Check if the life change is an attack of the team (or its invocations) on an enemy
     *
     * @param challenge The challenge
     * @param fighter The fighter which has lost life points
     * @param caster The fighter which has caused the damage
     */
    static boolean isAttack(FightChallenge challenge, Fighter fighter, Fighter caster) {
        return challenge.challenges().isEnemy(fighter) && challenge.challenges().isAlly(caster);
    }
}
