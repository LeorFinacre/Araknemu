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
     * The minimal quantity of resources harvested with the skill
     *
     * @param skill The harvest skill
     */
    public @Positive int minHarvestQuantity(JobSkill skill) {
        return 1 + Math.max(level() - skill.minLevel(), 0) / 5;
    }

    /**
     * The maximal quantity of resources harvested with the skill
     *
     * @param skill The harvest skill
     */
    public @Positive int maxHarvestQuantity(JobSkill skill) {
        return minHarvestQuantity(skill) + 1;
    }

    /**
     * The harvest duration, in milliseconds : 12 seconds, minus 0.1 second per level
     */
    public @NonNegative int harvestDuration() {
        return Math.max(12000 - level() * 100, 0);
    }

    /**
     * The pods bonus given by the job : 5 pods per level, and 1000 pods at the level 100
     */
    public @NonNegative int podsBonus() {
        final int level = level();

        return level * 5 + (level >= JobExperience.MAX_LEVEL ? 1000 : 0);
    }
}
