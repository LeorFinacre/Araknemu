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

package fr.quatrevieux.araknemu.game.exploration.interactive.skill;

import fr.quatrevieux.araknemu.data.world.entity.job.JobSkill;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObject;
import fr.quatrevieux.araknemu.game.job.GameJob;
import fr.quatrevieux.araknemu.game.job.JobService;
import fr.quatrevieux.araknemu.game.job.craft.CraftService;

/**
 * Open a craft table on a workshop (saw, anvil, oven...)
 *
 * The player must have learned the job, equipped one of its tools, and reached the level of the skill
 */
public final class Craft extends AbstractInstantSkill {
    private final JobSkill skill;
    private final JobService jobService;
    private final CraftService craftService;

    public Craft(JobSkill skill, JobService jobService, CraftService craftService) {
        this.skill = skill;
        this.jobService = jobService;
        this.craftService = craftService;
    }

    @Override
    public int id() {
        return skill.id();
    }

    @Override
    public boolean start(ExplorationPlayer player, InteractiveObject object) {
        if (player.interactions().busy()) {
            return false;
        }

        // Craft skill without job, like "Concasser des ressources" : usable by everyone
        if (skill.jobId() == CraftService.NO_JOB) {
            craftService.open(player, null, skill);

            return true;
        }

        final GameJob job = jobService.currentJob(player.player());

        if (job == null || job.job().id() != skill.jobId() || job.level() < skill.minLevel()) {
            return false;
        }

        craftService.open(player, job, skill);

        return true;
    }
}
