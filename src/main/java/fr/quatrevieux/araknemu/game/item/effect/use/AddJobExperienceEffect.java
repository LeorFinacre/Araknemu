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

package fr.quatrevieux.araknemu.game.item.effect.use;

import fr.quatrevieux.araknemu.data.constant.Job;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.cell.ExplorationMapCell;
import fr.quatrevieux.araknemu.game.item.effect.UseEffect;
import fr.quatrevieux.araknemu.game.job.GameJob;
import fr.quatrevieux.araknemu.game.job.JobService;
import fr.quatrevieux.araknemu.network.game.out.job.JobError;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.function.Supplier;

/**
 * Give experience to a job, like the job scrolls ("Parchemin de Bûcheron") : "+ #3 d'XP dans le métier #2"
 * The job id is the second parameter of the effect, and the experience the third one
 * The experience rate of the jobs is not applied : the scroll gives the displayed experience
 */
public final class AddJobExperienceEffect implements UseEffectHandler {
    private final Supplier<JobService> service;

    public AddJobExperienceEffect(Supplier<JobService> service) {
        this.service = service;
    }

    @Override
    public void apply(UseEffect effect, ExplorationPlayer caster) {
        final GameJob job = job(effect, caster);
        final int experience = effect.arguments()[2];

        if (job != null && experience > 0) {
            service.get().addExperience(caster.player(), job, experience);
        }
    }

    @Override
    public boolean check(UseEffect effect, ExplorationPlayer caster) {
        if (job(effect, caster) == null) {
            caster.send(JobError.notPracticed(effect.arguments()[1]));

            return false;
        }

        return true;
    }

    @Override
    public boolean checkTarget(UseEffect effect, ExplorationPlayer caster, @Nullable ExplorationPlayer target, @Nullable ExplorationMapCell cell) {
        return false;
    }

    /**
     * Get the job of the effect, if learned by the player
     */
    private static @Nullable GameJob job(UseEffect effect, ExplorationPlayer caster) {
        final Job job = Job.byId(effect.arguments()[1]);

        return job != null ? caster.player().jobs().get(job) : null;
    }
}
