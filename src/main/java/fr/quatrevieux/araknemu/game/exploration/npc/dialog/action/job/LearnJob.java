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

package fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.job;

import fr.quatrevieux.araknemu.data.constant.Job;
import fr.quatrevieux.araknemu.data.world.entity.environment.npc.ResponseAction;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.DialogService;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.Action;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.ActionFactory;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.dialog.NextQuestion;
import fr.quatrevieux.araknemu.game.job.JobException;
import fr.quatrevieux.araknemu.game.job.JobService;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Learn a job
 * If the job cannot be learned, an error message is sent to the player
 *
 * Arguments: [job id],[success question],[failure question]
 * The questions are optional (0 or missing for none), and are displayed after the learning
 */
public final class LearnJob implements Action {
    private final JobService service;
    private final Job job;
    private final @Nullable Action onSuccess;
    private final @Nullable Action onFailure;

    public LearnJob(JobService service, Job job, @Nullable Action onSuccess, @Nullable Action onFailure) {
        this.service = service;
        this.job = job;
        this.onSuccess = onSuccess;
        this.onFailure = onFailure;
    }

    public LearnJob(JobService service, Job job) {
        this(service, job, null, null);
    }

    @Override
    public boolean check(ExplorationPlayer player) {
        return true;
    }

    @Override
    public void apply(ExplorationPlayer player) {
        Action next = onSuccess;

        try {
            service.learn(player.player(), job);
        } catch (JobException e) {
            player.send(e.error());
            next = onFailure;
        }

        if (next != null && next.check(player)) {
            next.apply(player);
        }
    }

    public static final class Factory implements ActionFactory {
        private final JobService service;
        private final DialogService dialogs;

        public Factory(JobService service, DialogService dialogs) {
            this.service = service;
            this.dialogs = dialogs;
        }

        @Override
        public String type() {
            return "LEARNJOB";
        }

        @Override
        public Action create(ResponseAction entity) {
            final String[] arguments = entity.arguments().split(",");
            final Job job;
            final int success;
            final int failure;

            try {
                job = Job.byId(Integer.parseInt(arguments[0].trim()));
                success = arguments.length > 1 ? Integer.parseInt(arguments[1].trim()) : 0;
                failure = arguments.length > 2 ? Integer.parseInt(arguments[2].trim()) : 0;
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid job " + entity.arguments(), e);
            }

            if (job == null) {
                throw new IllegalArgumentException("Invalid job " + entity.arguments());
            }

            return new LearnJob(service, job, question(success), question(failure));
        }

        private @Nullable Action question(int id) {
            return id > 0 ? new NextQuestion(dialogs, new int[] {id}) : null;
        }
    }
}
