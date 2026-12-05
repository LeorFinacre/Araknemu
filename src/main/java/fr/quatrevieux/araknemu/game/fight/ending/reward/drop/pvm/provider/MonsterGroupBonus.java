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

package fr.quatrevieux.araknemu.game.fight.ending.reward.drop.pvm.provider;

import fr.quatrevieux.araknemu.game.fight.ending.EndFightResults;
import fr.quatrevieux.araknemu.game.fight.team.FightTeam;
import fr.quatrevieux.araknemu.game.fight.team.MonsterGroupTeam;
import org.checkerframework.checker.index.qual.NonNegative;

/**
 * Compute the rate given by the bonus (stars) of the defeated monster group
 *
 * @see fr.quatrevieux.araknemu.game.monster.group.MonsterGroup#bonus()
 */
public final class MonsterGroupBonus {
    private MonsterGroupBonus() {
        // Utility class
    }

    /**
     * Get the multiplier to apply on the experience and drops : 1 without bonus, up to 3 with a 200% bonus
     *
     * @param results The fight results
     */
    public static double rate(EndFightResults results) {
        return 1 + percent(results) / 100.0;
    }

    /**
     * Get the bonus, in percent, of the defeated monster group
     * Returns 0 if there is no defeated monster group
     *
     * @param results The fight results
     */
    public static @NonNegative int percent(EndFightResults results) {
        for (FightTeam team : results.fight().teams()) {
            if (team instanceof MonsterGroupTeam && results.loosers().containsAll(team.fighters())) {
                return ((MonsterGroupTeam) team).group().bonus();
            }
        }

        return 0;
    }
}
