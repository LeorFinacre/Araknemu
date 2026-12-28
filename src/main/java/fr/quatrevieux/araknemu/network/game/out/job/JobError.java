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

package fr.quatrevieux.araknemu.network.game.out.job;

import fr.quatrevieux.araknemu.network.game.out.info.Error;

/**
 * Error messages related to the jobs
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Infos.as#L96
 */
public final class JobError {
    private JobError() {
        // Utility class
    }

    /**
     * The job cannot be learned
     *
     * @param jobId The job
     */
    public static Error cantLearn(int jobId) {
        return new Error(6, jobId);
    }

    /**
     * A minimal level is required in all the jobs to learn a new one
     *
     * @param level The required level
     */
    public static Error levelTooLow(int level) {
        return new Error(8, level);
    }

    /**
     * The player already knows the maximal number of jobs
     */
    public static Error tooManyJobs() {
        return new Error(9);
    }

    /**
     * The job is already learned
     */
    public static Error alreadyLearned() {
        return new Error(11);
    }

    /**
     * The job cannot be forgotten
     *
     * @param jobId The job
     */
    public static Error cantForget(int jobId) {
        return new Error(49, jobId);
    }

    /**
     * The player does not practice the job : "Tu n'exerces pas le métier %1."
     *
     * @param jobId The job
     */
    public static Error notPracticed(int jobId) {
        return new Error(46, jobId);
    }
}
