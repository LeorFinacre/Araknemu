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

package fr.quatrevieux.araknemu.game.mount;

import fr.quatrevieux.araknemu.util.Asserter;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;

/**
 * The experience table of the mounts, from the level 1 to 100
 */
public final class MountExperience {
    public static final int MAX_LEVEL = 100;

    private static final long[] EXPERIENCE = {
        0, 600, 1750, 2750, 4000, 5500, 7250, 9250, 11500, 14000,
        16750, 19750, 23000, 26500, 30250, 34250, 38500, 43000, 47750, 52750,
        58000, 63500, 69250, 75250, 81500, 88000, 94750, 101750, 109000, 116500,
        124250, 132250, 140500, 149000, 157750, 166750, 176000, 185500, 195250, 205250,
        215500, 226000, 236750, 247750, 259000, 270500, 282250, 294250, 306500, 319000,
        331750, 344750, 358000, 371500, 385250, 399250, 413500, 428000, 442750, 457750,
        473000, 488500, 504250, 520250, 536500, 553000, 569750, 586750, 604000, 621500,
        639250, 657250, 675500, 694000, 712750, 731750, 751000, 770500, 790250, 810250,
        830500, 851000, 871750, 892750, 914000, 935500, 957250, 979250, 1001500, 1024000,
        1046750, 1069750, 1093000, 1116500, 1140250, 1164250, 1188500, 1213000, 1237750, 1262750,
    };

    private MountExperience() {
        // Utility class
    }

    /**
     * Get the mount level from the experience
     *
     * @param experience The mount experience
     */
    public static @Positive int level(@NonNegative long experience) {
        int level = 1;

        while (level < EXPERIENCE.length && EXPERIENCE[level] <= experience) {
            ++level;
        }

        return level;
    }

    /**
     * Get the minimal experience of the level
     *
     * @param level The mount level
     */
    public static @NonNegative long min(@Positive int level) {
        return get(level - 1);
    }

    /**
     * Get the experience required for the next level
     * For the maximal level, the experience of this level is returned
     *
     * @param level The mount level
     */
    public static @NonNegative long next(@Positive int level) {
        return get(level);
    }

    /**
     * Get the maximal experience of a mount (i.e. the experience of the level 100)
     */
    public static @NonNegative long max() {
        return get(MAX_LEVEL - 1);
    }

    private static @NonNegative long get(int index) {
        if (index < 0) {
            return 0;
        }

        if (index >= EXPERIENCE.length) {
            return Asserter.assertNonNegative(EXPERIENCE[EXPERIENCE.length - 1]);
        }

        return Asserter.assertNonNegative(EXPERIENCE[index]);
    }
}
