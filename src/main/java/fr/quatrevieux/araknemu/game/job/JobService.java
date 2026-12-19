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

import fr.quatrevieux.araknemu.core.event.EventsSubscriber;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.data.constant.Job;
import fr.quatrevieux.araknemu.data.living.entity.player.PlayerJob;
import fr.quatrevieux.araknemu.data.living.repository.player.PlayerJobRepository;
import fr.quatrevieux.araknemu.data.world.entity.job.JobSkill;
import fr.quatrevieux.araknemu.data.world.entity.job.JobTool;
import fr.quatrevieux.araknemu.data.world.repository.job.JobSkillRepository;
import fr.quatrevieux.araknemu.data.world.repository.job.JobToolRepository;
import fr.quatrevieux.araknemu.game.listener.player.job.SendJobTool;
import fr.quatrevieux.araknemu.game.listener.player.job.SendJobs;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.event.PlayerLoaded;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.game.player.inventory.slot.WeaponSlot;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import fr.quatrevieux.araknemu.network.game.out.job.JobError;
import fr.quatrevieux.araknemu.network.game.out.job.JobLevelUp;
import fr.quatrevieux.araknemu.network.game.out.job.JobRemoved;
import fr.quatrevieux.araknemu.network.game.out.job.JobOptions;
import fr.quatrevieux.araknemu.network.game.out.job.JobSkills;
import fr.quatrevieux.araknemu.network.game.out.job.JobToolEquipped;
import fr.quatrevieux.araknemu.network.game.out.job.JobXp;
import fr.quatrevieux.araknemu.network.game.out.object.InventoryWeight;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Handle the jobs of the players
 *
 * Rules :
 * - A player can learn up to 3 base jobs, and up to 3 specializations (smithmagic)
 * - All the base jobs (resp. specializations) must be at least level 30 to learn a new one
 * - A specialization requires its base job at level 65
 */
public final class JobService implements EventsSubscriber {
    public static final int MAX_BASE_JOBS = 3;
    public static final int MAX_SPECIALIZATIONS = 3;
    public static final int MIN_LEVEL_FOR_NEW_JOB = 30;
    public static final int MIN_LEVEL_FOR_SPECIALIZATION = 65;

    private final PlayerJobRepository repository;
    private final JobSkillRepository skillRepository;
    private final JobToolRepository toolRepository;
    private final double xpRate;

    private @MonotonicNonNull Map<Job, List<JobSkill>> skills;
    private @MonotonicNonNull Map<Integer, List<Job>> tools;

    public JobService(PlayerJobRepository repository, JobSkillRepository skillRepository, JobToolRepository toolRepository) {
        this(repository, skillRepository, toolRepository, 1.0);
    }

    /**
     * @param xpRate The multiplier of the experience gained by harvesting and crafting
     */
    public JobService(PlayerJobRepository repository, JobSkillRepository skillRepository, JobToolRepository toolRepository, double xpRate) {
        this.repository = repository;
        this.skillRepository = skillRepository;
        this.toolRepository = toolRepository;
        this.xpRate = xpRate;
    }

    @Override
    public Listener[] listeners() {
        return new Listener[] {
            new Listener<PlayerLoaded>() {
                @Override
                public void on(PlayerLoaded event) {
                    load(event.player());
                    event.player().dispatcher().add(new SendJobs(event.player(), JobService.this));
                    event.player().dispatcher().add(new SendJobTool(event.player(), JobService.this));
                }

                @Override
                public Class<PlayerLoaded> event() {
                    return PlayerLoaded.class;
                }
            },
        };
    }

    /**
     * Learn a new job
     *
     * @param player The player
     * @param job The job to learn
     *
     * @return The learned job
     *
     * @throws JobException When the job cannot be learned
     */
    public GameJob learn(GamePlayer player, Job job) {
        check(player.jobs(), job);

        final GameJob learned = create(job, new PlayerJob(player.id(), job.id()));

        repository.add(learned.entity());
        player.jobs().add(learned);

        player.send(new JobSkills(learned));
        player.send(new JobXp(learned));
        player.send(new JobOptions(player.jobs().index(learned), learned));
        player.send(Information.jobLearned(job.id()));

        if (currentJob(player) == learned) {
            player.send(new JobToolEquipped(learned));
        }

        return learned;
    }

    /**
     * Forget a job
     *
     * @param player The player
     * @param job The job to forget
     *
     * @throws JobException When the job is not learned
     */
    public void forget(GamePlayer player, Job job) {
        final boolean wasCurrent = player.jobs().has(job) && currentJob(player) == player.jobs().get(job);
        final GameJob removed = player.jobs().remove(job);

        if (removed == null) {
            throw new JobException(JobError.cantForget(job.id()));
        }

        repository.delete(removed.entity());

        player.send(new JobRemoved(job));
        player.send(new InventoryWeight(player));

        if (wasCurrent) {
            player.send(new JobToolEquipped(currentJob(player)));
        }
    }

    /**
     * Change the crafter options of the job, and save them
     *
     * @param player The job owner
     * @param job The job to change
     * @param options The options flags
     * @param minSlots The minimum number of ingredients
     */
    public void changeOptions(GamePlayer player, GameJob job, int options, int minSlots) {
        job.setOptions(options, minSlots);
        repository.add(job.entity());

        player.send(new JobOptions(player.jobs().index(job), job));
    }

    /**
     * Give the experience earned by practicing the job (harvest or craft), multiplied by the configured rate
     *
     * @param player The player
     * @param job The job
     * @param experience The base experience, before applying the rate
     *
     * @return The number of gained levels
     *
     * @see JobService#addExperience(GamePlayer, GameJob, long) To add the experience without the rate
     */
    public @NonNegative int gainExperience(GamePlayer player, GameJob job, @NonNegative long experience) {
        return addExperience(player, job, Math.max(Math.round(experience * xpRate), 0));
    }

    /**
     * Add experience to a learned job
     *
     * @param player The player
     * @param job The job
     * @param experience The experience to add
     *
     * @return The number of gained levels
     */
    public @NonNegative int addExperience(GamePlayer player, GameJob job, @NonNegative long experience) {
        final int levels = job.addExperience(experience);

        repository.add(job.entity());

        if (levels > 0) {
            // New skills may be available. The skills packet must be sent before the experience,
            // because the client recreates the job (without level) when receiving the skills
            player.send(new JobSkills(job));
        }

        player.send(new JobXp(job));

        if (levels > 0) {
            // The pods bonus has changed
            player.send(new JobLevelUp(job));
            player.send(new InventoryWeight(player));
        }

        return levels;
    }

    /**
     * Get all the harvest skills of the jobs
     */
    public List<JobSkill> harvestSkills() {
        return skills().values().stream()
            .flatMap(List::stream)
            .filter(JobSkill::harvest)
            .collect(Collectors.toList())
        ;
    }

    /**
     * Get all the craft skills of the jobs (i.e. skills which are not harvest skills)
     */
    public List<JobSkill> craftSkills() {
        return skills().values().stream()
            .flatMap(List::stream)
            .filter(skill -> !skill.harvest())
            .collect(Collectors.toList())
        ;
    }

    /**
     * Get the ids of all the skills of the jobs (harvest and craft)
     */
    public Set<Integer> allSkillIds() {
        return skillRepository.all().stream()
            .map(JobSkill::id)
            .collect(Collectors.toSet())
        ;
    }

    /**
     * Get the learned job which uses the given item as tool
     *
     * @param player The player
     * @param itemTemplateId The item template id of the tool
     *
     * @return The job, or null if the item is not a tool of a learned job
     */
    public @Nullable GameJob toolJob(GamePlayer player, int itemTemplateId) {
        for (Job job : tools().getOrDefault(itemTemplateId, Collections.emptyList())) {
            final GameJob learned = player.jobs().get(job);

            if (learned != null) {
                return learned;
            }
        }

        return null;
    }

    /**
     * Get the job of the tool equipped by the player
     *
     * @param player The player
     *
     * @return The job, or null if the player does not use a tool of a learned job
     */
    public @Nullable GameJob currentJob(GamePlayer player) {
        final Optional<InventoryEntry> weapon = player.inventory().bySlot(WeaponSlot.SLOT_ID);

        return weapon.map(entry -> toolJob(player, entry.item().template().id())).orElse(null);
    }

    /**
     * Check if the job can be learned
     *
     * @throws JobException When the job cannot be learned
     */
    private void check(PlayerJobs jobs, Job job) {
        if (jobs.has(job)) {
            throw new JobException(JobError.alreadyLearned());
        }

        final Job parent = job.parent();
        final List<GameJob> learned;
        final int max;

        if (parent != null) {
            final GameJob parentJob = jobs.get(parent);

            if (parentJob == null || parentJob.level() < MIN_LEVEL_FOR_SPECIALIZATION) {
                throw new JobException(JobError.cantLearn(job.id()));
            }

            learned = jobs.specializations();
            max = MAX_SPECIALIZATIONS;
        } else {
            learned = jobs.base();
            max = MAX_BASE_JOBS;
        }

        if (learned.size() >= max) {
            throw new JobException(JobError.tooManyJobs());
        }

        for (GameJob other : learned) {
            if (other.level() < MIN_LEVEL_FOR_NEW_JOB) {
                throw new JobException(JobError.levelTooLow(MIN_LEVEL_FOR_NEW_JOB));
            }
        }
    }

    /**
     * Load the jobs of the player from the database
     */
    private void load(GamePlayer player) {
        for (PlayerJob entity : repository.byPlayer(player.id())) {
            final Job job = Job.byId(entity.jobId());

            if (job != null) {
                player.jobs().add(create(job, entity));
            }
        }
    }

    private GameJob create(Job job, PlayerJob entity) {
        return new GameJob(job, entity, skills().getOrDefault(job, Collections.emptyList()));
    }

    private Map<Integer, List<Job>> tools() {
        if (tools != null) {
            return tools;
        }

        final Map<Integer, List<Job>> loaded = new HashMap<>();

        for (JobTool tool : toolRepository.all()) {
            final Job job = Job.byId(tool.jobId());

            if (job != null) {
                loaded.computeIfAbsent(tool.itemTemplateId(), key -> new ArrayList<>()).add(job);
            }
        }

        return tools = loaded;
    }

    private Map<Job, List<JobSkill>> skills() {
        if (skills != null) {
            return skills;
        }

        final Map<Job, List<JobSkill>> loaded = new EnumMap<>(Job.class);

        for (JobSkill skill : skillRepository.all()) {
            final Job job = Job.byId(skill.jobId());

            if (job != null) {
                loaded.computeIfAbsent(job, key -> new ArrayList<>()).add(skill);
            }
        }

        return skills = loaded;
    }
}
