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
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * An attacked enemy must be killed before attacking another one (challenge "Focus")
 */
public final class Focus implements ChallengeRule {
    private @Nullable Fighter current;

    @Override
    public void onLifeChanged(FightChallenge challenge, Fighter fighter, Fighter caster, int value) {
        if (value >= 0 || !Attacks.isAttack(challenge, fighter, caster)) {
            return;
        }

        final Fighter current = this.current;

        if (current != null && current != fighter && !current.dead()) {
            challenge.fail(caster);
            return;
        }

        this.current = fighter;
    }

    @Override
    public void onFighterDie(FightChallenge challenge, Fighter fighter, Fighter killer) {
        if (fighter == current) {
            current = null;
        }
    }
}
