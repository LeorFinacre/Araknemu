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

import fr.quatrevieux.araknemu.game.fight.challenge.FightChallenges;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.spell.Spell;
import fr.quatrevieux.araknemu.game.spell.effect.SpellEffect;

/**
 * Utility for checking the spells known by the characters of the team, to draw a challenge
 */
final class KnownSpells {
    private KnownSpells() {}

    /**
     * Check if at least one character of the team has a spell with one of the given effects
     *
     * @param challenges The challenges of the fight
     * @param effects The effect ids to search
     */
    static boolean hasEffect(FightChallenges challenges, int... effects) {
        for (Fighter character : challenges.characters()) {
            for (Spell spell : character.spells()) {
                if (hasEffect(spell, effects)) {
                    return true;
                }
            }
        }

        return false;
    }

    private static boolean hasEffect(Spell spell, int[] effects) {
        for (SpellEffect effect : spell.effects()) {
            for (int searched : effects) {
                if (effect.effect() == searched) {
                    return true;
                }
            }
        }

        return false;
    }
}
