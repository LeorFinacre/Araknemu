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
import fr.quatrevieux.araknemu.game.spell.Spell;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Characters must use only spells (challenge "Mystique") or only close combat attacks (challenge "Barbare")
 */
public final class SpellUsage implements ChallengeRule {
    private final boolean spellsAllowed;

    /**
     * @param spellsAllowed true if only spells are allowed, false if only close combat is allowed
     */
    public SpellUsage(boolean spellsAllowed) {
        this.spellsAllowed = spellsAllowed;
    }

    @Override
    public void onAction(FightChallenge challenge, Fighter performer, @Nullable Spell spell) {
        if (challenge.challenges().isCharacter(performer) && (spell != null) != spellsAllowed) {
            challenge.fail(performer);
        }
    }
}
