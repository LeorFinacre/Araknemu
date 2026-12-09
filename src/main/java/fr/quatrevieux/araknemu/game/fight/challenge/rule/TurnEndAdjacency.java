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

/**
 * Characters must, or must not, end their turn next to an enemy or an ally
 * Challenges "Hardi", "Collant", "Anachorète" and "Pusillanime"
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

        if (challenge.challenges().isCharacter(fighter) && hasAdjacent(challenge, fighter) != required) {
            challenge.fail(fighter);
        }
    }

    private boolean hasAdjacent(FightChallenge challenge, Fighter fighter) {
        for (FightTeam team : challenge.challenges().fight().teams()) {
            if ((team == fighter.team()) == enemies) {
                continue;
            }

            for (Fighter other : team.fighters()) {
                if (other != fighter && !other.dead() && fighter.cell().coordinate().distance(other.cell()) == 1) {
                    return true;
                }
            }
        }

        return false;
    }
}
