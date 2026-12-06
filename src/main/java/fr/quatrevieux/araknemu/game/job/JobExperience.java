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

package fr.quatrevieux.araknemu.game.job;

import fr.quatrevieux.araknemu.util.Asserter;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;

/**
 * The experience table of the jobs, from the level 1 to 100
 */
public final class JobExperience {
    public static final int MAX_LEVEL = 100;

    private static final long[] EXPERIENCE = {
        0, 50, 140, 271, 441, 653, 905, 1199, 1543, 1911,
        2330, 2792, 3297, 3840, 4439, 5078, 5762, 6493, 7280, 8097,
        8980, 9898, 10875, 11903, 12985, 14122, 15315, 16564, 17873, 19242,
        20672, 22166, 23726, 25353, 27048, 28815, 30656, 32572, 34566, 36641,
        38800, 41044, 43378, 45804, 48325, 50946, 53669, 56498, 59437, 62491,
        65664, 68960, 72385, 75943, 79640, 83482, 87475, 91624, 95937, 100421,
        105082, 109930, 114971, 120215, 125671, 131348, 137256, 143407, 149811, 156481,
        163429, 170669, 178214, 186080, 194283, 202839, 211765, 221082, 230808, 240964,
        251574, 262660, 274248, 286364, 299037, 312297, 326175, 340705, 355924, 371870,
        388582, 406106, 424486, 443772, 464016, 485274, 507604, 531071, 555541, 581687,
    };

    private JobExperience() {
        // Utility class
    }

    /**
     * Get the job level from the experience
     *
     * @param experience The job experience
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
     * @param level The job level
     */
    public static @NonNegative long min(@Positive int level) {
        return get(level - 1);
    }

    /**
     * Get the experience required for the next level
     * For the maximal level, the experience of this level is returned
     *
     * @param level The job level
     */
    public static @NonNegative long next(@Positive int level) {
        return get(level);
    }

    /**
     * Get the maximal experience of a job (i.e. the experience of the level 100)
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
