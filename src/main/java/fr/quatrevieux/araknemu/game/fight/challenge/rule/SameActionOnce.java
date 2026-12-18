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
import fr.quatrevieux.araknemu.game.fight.turn.FightTurn;
import fr.quatrevieux.araknemu.game.spell.Spell;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Each character can perform the same action (spell or close combat) only once
 * per fight (challenge "Économe") or per turn (challenge "Versatile")
 */
public final class SameActionOnce implements ChallengeRule {
    private static final int CLOSE_COMBAT = -1;

    private final boolean perTurn;
    private final Map<Fighter, Set<Integer>> usedActions = new HashMap<>();

    /**
     * @param perTurn true to reset the used actions at each turn
     */
    public SameActionOnce(boolean perTurn) {
        this.perTurn = perTurn;
    }

    @Override
    public void onTurnStarted(FightChallenge challenge, FightTurn turn) {
        if (perTurn) {
            usedActions.clear();
        }
    }

    @Override
    public void onAction(FightChallenge challenge, Fighter performer, @Nullable Spell spell) {
        if (!challenge.challenges().isCharacter(performer)) {
            return;
        }

        final int action = spell != null ? spell.id() : CLOSE_COMBAT;

        if (!usedActions.computeIfAbsent(performer, f -> new HashSet<>()).add(action)) {
            challenge.fail(performer);
        }
    }
}
