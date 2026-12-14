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
import fr.quatrevieux.araknemu.game.job.JobService;
import fr.quatrevieux.araknemu.network.game.out.job.JobError;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.function.Supplier;

/**
 * Forget a job, like the "Potion d'oubli de métier" : all the job experience is lost
 * The job id is the third parameter of the effect, or the first one on some items
 */
public final class ForgetJobEffect implements UseEffectHandler {
    private final Supplier<JobService> service;

    public ForgetJobEffect(Supplier<JobService> service) {
        this.service = service;
    }

    @Override
    public void apply(UseEffect effect, ExplorationPlayer caster) {
        final Job job = Job.byId(jobId(effect));

        if (job != null) {
            service.get().forget(caster.player(), job);
        }
    }

    @Override
    public boolean check(UseEffect effect, ExplorationPlayer caster) {
        final int jobId = jobId(effect);
        final Job job = Job.byId(jobId);

        if (job == null || !caster.player().jobs().has(job)) {
            caster.send(JobError.cantForget(jobId));

            return false;
        }

        return true;
    }

    @Override
    public boolean checkTarget(UseEffect effect, ExplorationPlayer caster, @Nullable ExplorationPlayer target, @Nullable ExplorationMapCell cell) {
        return false;
    }

    private static int jobId(UseEffect effect) {
        final int[] arguments = effect.arguments();

        return arguments[2] != 0 ? arguments[2] : arguments[0];
    }
}
