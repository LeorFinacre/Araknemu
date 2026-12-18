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

package fr.quatrevieux.araknemu.game.fight.challenge;

import fr.quatrevieux.araknemu.game.fight.ending.EndFightResults;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Compute the rewards bonus given by the succeed challenges
 * The challenges are checked (i.e. finished) before computing the bonus
 */
public final class ChallengeBonus {
    private ChallengeBonus() {}

    /**
     * The experience rate multiplier : 1 + sum of the succeed challenges experience bonus / 100
     */
    public static double experienceRate(EndFightResults results) {
        final FightChallenges challenges = finish(results);

        return challenges == null ? 1d : 1d + challenges.experienceBonus() / 100d;
    }

    /**
     * The drop rate multiplier : 1 + sum of the succeed challenges drop bonus / 100
     */
    public static double dropRate(EndFightResults results) {
        final FightChallenges challenges = finish(results);

        return challenges == null ? 1d : 1d + challenges.dropBonus() / 100d;
    }

    private static @Nullable FightChallenges finish(EndFightResults results) {
        final FightChallenges challenges = results.fight().attachment(FightChallenges.class);

        if (challenges != null) {
            challenges.finish(results);
        }

        return challenges;
    }
}
