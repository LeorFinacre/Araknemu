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

import fr.quatrevieux.araknemu.data.world.entity.job.JobSkill;
import fr.quatrevieux.araknemu.game.job.GameJob;

import java.util.Collection;
import java.util.Collections;
import java.util.stream.Collectors;

/**
 * Send the jobs with their available skills
 *
 * Format: JS|[job id];[skill],[skill]...|...
 * With skill format :
 * - harvest skill: [skill id]~[min quantity]~[max quantity]~0~[duration in ms]
 * - craft skill: [skill id]~[slots]~0~0~[success chance]
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Job.as#L23
 */
public final class JobSkills {
    private final Collection<GameJob> jobs;

    public JobSkills(Collection<GameJob> jobs) {
        this.jobs = jobs;
    }

    public JobSkills(GameJob job) {
        this(Collections.singleton(job));
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("JS");

        for (GameJob job : jobs) {
            sb.append('|').append(job.job().id()).append(';').append(
                job.skills().stream().map(skill -> skill(job, skill)).collect(Collectors.joining(","))
            );
        }

        return sb.toString();
    }

    private static String skill(GameJob job, JobSkill skill) {
        if (skill.harvest()) {
            return skill.id() + "~" + job.minHarvestQuantity(skill) + "~" + job.maxHarvestQuantity(skill) + "~0~" + job.harvestDuration();
        }

        return skill.id() + "~" + job.craftSlots() + "~0~0~" + job.craftSuccessChance();
    }
}
