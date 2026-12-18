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
import fr.quatrevieux.araknemu.game.spell.Spell;
import fr.quatrevieux.araknemu.game.spell.effect.SpellEffect;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Characters and their invocations must not cast a spell with one of the given effects
 * Challenges "Circulez !" (movement points removal), "Le temps qui court" (action points removal)
 * and "Perdu de vue" (range removal)
 */
public final class ForbiddenEffects implements ChallengeRule {
    private final int[] effects;

    public ForbiddenEffects(int... effects) {
        this.effects = effects;
    }

    /**
     * The challenge can be drawn only if a character can use one of the forbidden effects
     */
    @Override
    public boolean eligible(FightChallenges challenges) {
        return KnownSpells.hasEffect(challenges, effects);
    }

    @Override
    public void onAction(FightChallenge challenge, Fighter performer, @Nullable Spell spell) {
        if (spell == null || !challenge.challenges().isAlly(performer)) {
            return;
        }

        for (SpellEffect effect : spell.effects()) {
            for (int forbidden : effects) {
                if (effect.effect() == forbidden) {
                    challenge.fail(performer);
                    return;
                }
            }
        }
    }
}
