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

import fr.quatrevieux.araknemu.game.fight.castable.spell.LaunchedSpells;
import fr.quatrevieux.araknemu.game.fight.challenge.ChallengeRule;
import fr.quatrevieux.araknemu.game.fight.challenge.FightChallenge;
import fr.quatrevieux.araknemu.game.fight.challenge.FightChallenges;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.fight.turn.FightTurn;
import fr.quatrevieux.araknemu.game.spell.Spell;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * A spell must be cast each time it is available (i.e. not on cooldown), during the whole fight
 * Used by the challenges Jardinier (Cawotte), Fossoyeur (Chaferfu), Casino Royal (Roulette) and Araknophile (Arakne)
 *
 * The challenge can be drawn only if a character knows the spell, with a minimal level
 * The rule is checked at the end of the turn of each character which knows the spell
 */
public final class CastWhenAvailable implements ChallengeRule {
    private final int spellId;
    private final @Positive int minLevel;

    private boolean cast = false;

    /**
     * @param spellId The spell to cast
     * @param minLevel The minimal level of the spell, for at least one character, to draw the challenge
     */
    public CastWhenAvailable(int spellId, @Positive int minLevel) {
        this.spellId = spellId;
        this.minLevel = minLevel;
    }

    @Override
    public boolean eligible(FightChallenges challenges) {
        return challenges.characters().stream()
            .anyMatch(fighter -> fighter.spells().has(spellId) && fighter.spells().get(spellId).level() >= minLevel)
        ;
    }

    @Override
    public void onTurnStarted(FightChallenge challenge, FightTurn turn) {
        cast = false;
    }

    @Override
    public void onAction(FightChallenge challenge, Fighter performer, @Nullable Spell spell) {
        if (spell != null && spell.id() == spellId) {
            cast = true;
        }
    }

    @Override
    public void onTurnTerminated(FightChallenge challenge, FightTurn turn) {
        final Fighter fighter = turn.fighter();

        if (cast || !challenge.challenges().isCharacter(fighter) || !fighter.spells().has(spellId)) {
            return;
        }

        final LaunchedSpells history = fighter.attachment(LaunchedSpells.class);

        if (history == null || history.valid(fighter.spells().get(spellId), fighter.cell())) {
            challenge.fail(fighter);
        }
    }
}
