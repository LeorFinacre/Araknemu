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

import fr.quatrevieux.araknemu.data.constant.Job;
import fr.quatrevieux.araknemu.data.living.entity.player.PlayerJob;
import fr.quatrevieux.araknemu.data.world.entity.job.JobSkill;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;

import java.util.List;
import java.util.stream.Collectors;

/**
 * A job learned by a player
 */
public final class GameJob {
    /**
     * Experience of a successful craft, by number of ingredients : [experience, min level, max level (excluded)]
     * No experience is given at level 100
     */
    private static final int[][] CRAFT_EXPERIENCE = {
        {1, 1, 10},
        {10, 1, 60},
        {25, 10, 80},
        {50, 20, 100},
        {100, 40, 100},
        {250, 60, 100},
        {500, 80, 100},
    };

    private static final int OPTIONS_MASK = 7;

    private final Job job;
    private final PlayerJob entity;
    private final List<JobSkill> skills;

    /**
     * @param job The job
     * @param entity The saved job of the player
     * @param skills All the skills of the job
     */
    public GameJob(Job job, PlayerJob entity, List<JobSkill> skills) {
        this.job = job;
        this.entity = entity;
        this.skills = skills;
    }

    public Job job() {
        return job;
    }

    public PlayerJob entity() {
        return entity;
    }

    /**
     * The crafter options, as bit flags : 1 = not free, 2 = free if the craft fails, 4 = the customer must give the resources
     */
    public int options() {
        return entity.options();
    }

    /**
     * The minimum number of ingredients of the recipes made for the other players
     */
    public int minSlots() {
        return entity.minSlots();
    }

    /**
     * Change the crafter options
     *
     * @param options The options flags. Unknown flags are ignored.
     * @param minSlots The minimum number of ingredients, between 2 and the number of slots of the job
     */
    public void setOptions(int options, int minSlots) {
        entity.setOptions(options & OPTIONS_MASK);
        entity.setMinSlots(Math.max(PlayerJob.DEFAULT_MIN_SLOTS, Math.min(minSlots, craftSlots())));
    }

    /**
     * The current job level
     */
    public @Positive int level() {
        return JobExperience.level(entity.experience());
    }

    /**
     * The current job experience
     */
    public @NonNegative long experience() {
        return entity.experience();
    }

    /**
     * Add experience to the job, up to the maximal level
     *
     * @param experience The experience to add
     *
     * @return The number of gained levels
     */
    public @NonNegative int addExperience(@NonNegative long experience) {
        final int level = level();

        entity.setExperience(Math.min(entity.experience() + experience, JobExperience.max()));

        return Math.max(level() - level, 0);
    }

    /**
     * The skills available for the current job level
     */
    public List<JobSkill> skills() {
        final int level = level();

        return skills.stream().filter(skill -> skill.minLevel() <= level).collect(Collectors.toList());
    }

    /**
     * The maximal number of ingredients (slots) of a craft : 2 at the level 1, up to 8 at the level 100
     */
    public @Positive int craftSlots() {
        final int level = level();

        if (level < 10) {
            return 2;
        }

        if (level >= JobExperience.MAX_LEVEL) {
            return 8;
        }

        return Math.min(level / 20 + 3, 7);
    }

    /**
     * The success chance, in percent, of a craft which uses all the slots : 50% before the level 10, up to 99% at the level 100
     */
    public @Positive int craftSuccessChance() {
        final int level = level();

        if (level < 10) {
            return 50;
        }

        return 54 + (level / 10 - 1) * 5;
    }

    /**
     * The success chance, in percent, of a craft with the given number of ingredients
     * A recipe which lets at least two free slots always succeeds, otherwise {@link GameJob#craftSuccessChance()} is used
     *
     * @param ingredients The number of different ingredients of the recipe
     */
    public @Positive int craftSuccessChance(int ingredients) {
        if (ingredients <= craftSlots() - 2) {
            return 100;
        }

        return craftSuccessChance();
    }

    /**
     * The job experience gained by a successful craft
     * Only the recipes adapted to the job level give experience, and no experience is given at level 100
     *
     * @param ingredients The number of different ingredients of the recipe
     */
    @SuppressWarnings("index") // The rows of CRAFT_EXPERIENCE always have 3 values
    public @NonNegative int craftExperience(int ingredients) {
        if (ingredients < 1 || ingredients > CRAFT_EXPERIENCE.length) {
            return 0;
        }

        final int[] row = CRAFT_EXPERIENCE[ingredients - 1];
        final int level = level();

        return level >= row[1] && level < row[2] ? row[0] : 0;
    }

    /**
     * The minimal quantity of resources harvested with the skill
     * Always 1, except at level 100 where it is 6
     * The fisherman always catches one fish
     *
     * @param skill The harvest skill
     */
    public @Positive int minHarvestQuantity(JobSkill skill) {
        if (job == Job.FISHERMAN) {
            return 1;
        }

        return level() >= JobExperience.MAX_LEVEL ? 6 : 1;
    }

    /**
     * The maximal quantity of resources harvested with the skill
     * 2 when the resource is unlocked, +1 every 5 levels, and +5 at level 100 (at least 8)
     * The fisherman always catches one fish
     *
     * @param skill The harvest skill
     */
    public @Positive int maxHarvestQuantity(JobSkill skill) {
        if (job == Job.FISHERMAN) {
            return 1;
        }

        final int level = level();
        final int max = 2 + Math.max(level / 5 - skill.minLevel() / 5, 0) + (level >= JobExperience.MAX_LEVEL ? 5 : 0);

        return level >= JobExperience.MAX_LEVEL ? Math.max(max, 8) : Math.max(max, minHarvestQuantity(skill));
    }

    /**
     * The job experience gained by harvesting a resource with the skill : 10 xp, plus 1 xp every 2 levels of the resource
     *
     * @param skill The harvest skill
     */
    public @Positive int harvestExperience(JobSkill skill) {
        return 10 + Math.max(skill.minLevel(), 0) / 2;
    }

    /**
     * The harvest duration, in milliseconds : 12 seconds at level 1, decreased of 0.1 second per level, up to 2 seconds at level 100
     */
    public @NonNegative int harvestDuration() {
        return Math.max(12000 - (level() - 1) * 10000 / (JobExperience.MAX_LEVEL - 1), 2000);
    }

    /**
     * The pods bonus given by the job : 5 pods per level, and 1000 pods at the level 100
     */
    public @NonNegative int podsBonus() {
        final int level = level();

        return level * 5 + (level >= JobExperience.MAX_LEVEL ? 1000 : 0);
    }
}
