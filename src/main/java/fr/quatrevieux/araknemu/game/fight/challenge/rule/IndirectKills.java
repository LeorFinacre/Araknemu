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

import fr.quatrevieux.araknemu.game.fight.castable.effect.Element;
import fr.quatrevieux.araknemu.game.fight.challenge.ChallengeRule;
import fr.quatrevieux.araknemu.game.fight.challenge.FightChallenge;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;

/**
 * Challenge "Mains propres" : the enemies must not be killed by direct damage of the characters
 * Traps, glyphs, poisons, push damage, reflected damage and summons attacks are allowed
 */
public final class IndirectKills implements ChallengeRule {
    @Override
    public void onElementDamage(FightChallenge challenge, Fighter target, Fighter caster, Element element, boolean direct) {
        if (direct && target.dead() && challenge.challenges().isEnemy(target) && challenge.challenges().isCharacter(caster)) {
            challenge.fail(caster);
        }
    }
}
