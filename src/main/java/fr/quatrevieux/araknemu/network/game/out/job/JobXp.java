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

import fr.quatrevieux.araknemu.game.job.GameJob;
import fr.quatrevieux.araknemu.game.job.JobExperience;

import java.util.Collection;
import java.util.Collections;

/**
 * Send the level and the experience of the jobs
 *
 * Format: JX|[job id];[level];[min xp];[current xp];[next level xp]|...
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Job.as#L51
 */
public final class JobXp {
    private final Collection<GameJob> jobs;

    public JobXp(Collection<GameJob> jobs) {
        this.jobs = jobs;
    }

    public JobXp(GameJob job) {
        this(Collections.singleton(job));
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("JX");

        for (GameJob job : jobs) {
            final int level = job.level();

            sb.append('|')
                .append(job.job().id()).append(';')
                .append(level).append(';')
                .append(JobExperience.min(level)).append(';')
                .append(job.experience()).append(';')
                .append(JobExperience.next(level))
            ;
        }

        return sb.toString();
    }
}
