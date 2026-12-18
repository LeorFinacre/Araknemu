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

/**
 * A character which kills an enemy must kill exactly a second one during its turn (challenge "Deux pour le prix d'un")
 */
public final class TwoKillsPerTurn implements ChallengeRule {
    private int kills = 0;

    @Override
    public void onTurnStarted(FightChallenge challenge, FightTurn turn) {
        kills = 0;
    }

    @Override
    public void onFighterDie(FightChallenge challenge, Fighter fighter, Fighter killer) {
        if (!challenge.challenges().isEnemy(fighter) || !challenge.challenges().isAlly(killer)) {
            return;
        }

        if (++kills > 2) {
            challenge.fail(killer);
        }
    }

    @Override
    public void onTurnTerminated(FightChallenge challenge, FightTurn turn) {
        if (kills == 1) {
            challenge.fail(turn.fighter());
        }
    }

    @Override
    public boolean succeeded(FightChallenge challenge) {
        return kills != 1;
    }
}
