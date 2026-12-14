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
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Challenge "Elémentaire" : the characters must use the same attack element during the whole fight
 * The element is the one of the first damage applied by a character on an enemy
 */
public final class SameElement implements ChallengeRule {
    private @Nullable Element element;

    @Override
    public void onElementDamage(FightChallenge challenge, Fighter target, Fighter caster, Element element, boolean direct) {
        if (!challenge.challenges().isCharacter(caster) || !challenge.challenges().isEnemy(target)) {
            return;
        }

        final Element current = this.element;

        if (current == null) {
            this.element = element;
        } else if (current != element) {
            challenge.fail(caster);
        }
    }
}
