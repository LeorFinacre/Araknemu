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

package fr.quatrevieux.araknemu.game.admin.player;

import fr.quatrevieux.araknemu.common.account.Permission;
import fr.quatrevieux.araknemu.data.constant.Job;
import fr.quatrevieux.araknemu.game.admin.AbstractCommand;
import fr.quatrevieux.araknemu.game.admin.AdminPerformer;
import fr.quatrevieux.araknemu.game.job.GameJob;
import fr.quatrevieux.araknemu.game.job.JobException;
import fr.quatrevieux.araknemu.game.job.JobExperience;
import fr.quatrevieux.araknemu.game.job.JobService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import org.kohsuke.args4j.Argument;

/**
 * Display and manage the jobs of a player
 */
public final class Jobs extends AbstractCommand<Jobs.Arguments> {
    private final GamePlayer player;
    private final JobService service;

    public Jobs(GamePlayer player, JobService service) {
        this.player = player;
        this.service = service;
    }

    @Override
    protected void build(Builder builder) {
        builder
            .help(
                formatter -> formatter
                    .description("Display and manage the jobs of the player")
                    .line("Actions:")
                    .line("  list : display the learned jobs (default action)")
                    .line("  learn [job id] : learn a job, the learning rules are applied (max 3 jobs, level 30...)")
                    .line("  forget [job id] : forget a job, all its experience is lost")
                    .line("  xp [job id] [xp] : add experience to a learned job")
                    .line("  level [job id] [level] : set the level of a learned job (it can only increase)")
                    .example("job", "Display the jobs of the current player")
                    .example("job learn 2", "Learn the lumberjack job")
                    .example("job level 2 65", "Set the lumberjack job to the level 65")
                    .example("@John job xp 24 1000", "Add 1000 xp to the miner job of John")
            )
            .requires(Permission.MANAGE_PLAYER)
            .arguments(Arguments::new)
        ;
    }

    @Override
    public String name() {
        return "job";
    }

    @Override
    public void execute(AdminPerformer performer, Arguments arguments) {
        if ("list".equals(arguments.action)) {
            list(performer);
            return;
        }

        final Job job = Job.byId(arguments.job);

        if (job == null) {
            performer.error("Invalid job {}", arguments.job);
            return;
        }

        try {
            switch (arguments.action) {
                case "learn":
                    service.learn(player, job);
                    performer.success("The job {} is learned", job);
                    return;

                case "forget":
                    service.forget(player, job);
                    performer.success("The job {} is forgotten", job);
                    return;

                case "xp":
                    addExperience(performer, job, arguments.value);
                    return;

                case "level":
                    setLevel(performer, job, arguments.value);
                    return;

                default:
                    performer.error("Invalid action {}", arguments.action);
            }
        } catch (JobException e) {
            performer.error("Cannot perform the action: {}", e.error());
        }
    }

    private void list(AdminPerformer performer) {
        if (player.jobs().all().isEmpty()) {
            performer.info("The player has no job");
            return;
        }

        for (GameJob job : player.jobs().all()) {
            performer.info("{} ({}) : level {} ({} xp)", job.job(), job.job().id(), job.level(), job.experience());
        }
    }

    private void addExperience(AdminPerformer performer, Job job, long value) {
        final GameJob learned = player.jobs().get(job);

        if (learned == null) {
            performer.error("The job {} is not learned", job);
            return;
        }

        if (value <= 0) {
            performer.error("The experience must be positive");
            return;
        }

        service.addExperience(player, learned, value);
        performer.success("The job {} is now level {} ({} xp)", job, learned.level(), learned.experience());
    }

    private void setLevel(AdminPerformer performer, Job job, long value) {
        final GameJob learned = player.jobs().get(job);

        if (learned == null) {
            performer.error("The job {} is not learned", job);
            return;
        }

        if (value < 1 || value > JobExperience.MAX_LEVEL) {
            performer.error("The level must be between 1 and {}", JobExperience.MAX_LEVEL);
            return;
        }

        final long experience = JobExperience.min((int) value) - learned.experience();

        if (experience > 0) {
            service.addExperience(player, learned, experience);
        }

        performer.success("The job {} is now level {} ({} xp)", job, learned.level(), learned.experience());
    }

    public static final class Arguments {
        @Argument(index = 0, metaVar = "ACTION", usage = "The action : list, learn, forget, xp or level")
        private String action = "list";

        @Argument(index = 1, metaVar = "JOB", usage = "The job id")
        private int job = 0;

        @Argument(index = 2, metaVar = "VALUE", usage = "The experience to add, or the level to set")
        private long value = 0;
    }
}
