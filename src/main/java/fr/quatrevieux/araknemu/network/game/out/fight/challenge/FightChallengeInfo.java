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

package fr.quatrevieux.araknemu.network.game.out.fight.challenge;

import fr.quatrevieux.araknemu.game.fight.challenge.FightChallenge;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;

/**
 * Display a challenge of the fight
 *
 * Format: Gd[id];[show target 0|1];[target id];[xp bonus];[team xp bonus];[drop bonus];[team drop bonus]
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Game.as#L1650
 */
public final class FightChallengeInfo {
    private final FightChallenge challenge;

    public FightChallengeInfo(FightChallenge challenge) {
        this.challenge = challenge;
    }

    @Override
    public String toString() {
        final Fighter target = challenge.target();

        return "Gd" + challenge.id() + ";"
            + (target != null ? "1;" + target.id() : "0;") + ";"
            + challenge.experienceBonus() + ";0;"
            + challenge.dropBonus() + ";0"
        ;
    }
}
