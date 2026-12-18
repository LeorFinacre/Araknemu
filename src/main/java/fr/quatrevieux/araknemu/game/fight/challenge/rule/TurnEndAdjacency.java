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
import fr.quatrevieux.araknemu.game.fight.team.FightTeam;
import fr.quatrevieux.araknemu.game.fight.turn.FightTurn;

import java.util.ArrayList;
import java.util.List;

/**
 * Characters must, or must not, end their turn next to an enemy or an ally
 * Challenges "Hardi", "Collant", "Anachorète" and "Pusillanime"
 *
 * When the adjacency is required, the turn is not checked if there is no other living fighter to be adjacent to
 * (e.g. the last enemy is killed during the last turn of the fight)
 */
public final class TurnEndAdjacency implements ChallengeRule {
    private final boolean enemies;
    private final boolean required;

    /**
     * @param enemies true to check the adjacent enemies, false for the adjacent allies
     * @param required true if the character must be adjacent, false if it must not
     */
    public TurnEndAdjacency(boolean enemies, boolean required) {
        this.enemies = enemies;
        this.required = required;
    }

    @Override
    public void onTurnTerminated(FightChallenge challenge, FightTurn turn) {
        final Fighter fighter = turn.fighter();

        if (!challenge.challenges().isCharacter(fighter)) {
            return;
        }

        boolean alive = false;

        for (Fighter other : others(challenge, fighter)) {
            if (other.dead()) {
                continue;
            }

            if (fighter.cell().coordinate().distance(other.cell()) == 1) {
                if (!required) {
                    challenge.fail(fighter);
                }

                return;
            }

            alive = true;
        }

        // Not adjacent : fail only if a living fighter could have been joined
        if (required && alive) {
            challenge.fail(fighter);
        }
    }

    /**
     * Get the fighters to check : the enemies, or the allies without the fighter itself
     */
    private List<Fighter> others(FightChallenge challenge, Fighter fighter) {
        final List<Fighter> others = new ArrayList<>();

        for (FightTeam team : challenge.challenges().fight().teams()) {
            if ((team == fighter.team()) == enemies) {
                continue;
            }

            for (Fighter other : team.fighters()) {
                if (other != fighter) {
                    others.add(other);
                }
            }
        }

        return others;
    }
}
