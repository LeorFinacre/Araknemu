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
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * The jobs learned by a player
 */
public final class PlayerJobs {
    // The order of the jobs is the order of the client : the job options use the index of the job
    private final Map<Job, GameJob> jobs = Collections.synchronizedMap(new LinkedHashMap<>());
    private volatile boolean publicMode = false;

    /**
     * Is the public mode of the crafter enabled ?
     * The other players can ask the crafter to craft for them when he's near a workshop
     */
    public boolean publicMode() {
        return publicMode;
    }

    /**
     * Enable or disable the public mode of the crafter
     */
    public void setPublicMode(boolean publicMode) {
        this.publicMode = publicMode;
    }

    /**
     * Get all the learned jobs
     */
    public Collection<GameJob> all() {
        synchronized (jobs) {
            return Collections.unmodifiableList(new ArrayList<>(jobs.values()));
        }
    }

    /**
     * Get the index of the job, as known by the client
     *
     * @return The index, or -1 if the job is not learned
     */
    public int index(GameJob job) {
        return new ArrayList<>(all()).indexOf(job);
    }

    /**
     * Get a job by its index, as known by the client
     *
     * @return The job, or null if the index is invalid
     */
    public @Nullable GameJob byIndex(int index) {
        final List<GameJob> all = new ArrayList<>(all());

        return index >= 0 && index < all.size() ? all.get(index) : null;
    }

    /**
     * Get a learned job
     *
     * @param job The job
     *
     * @return The learned job, or null if the job is not learned
     */
    public @Nullable GameJob get(Job job) {
        return jobs.get(job);
    }

    /**
     * Check if the job is learned
     */
    public boolean has(Job job) {
        return jobs.containsKey(job);
    }

    /**
     * Get the learned base jobs (i.e. not specializations)
     */
    public List<GameJob> base() {
        return all().stream().filter(job -> !job.job().specialization()).collect(Collectors.toList());
    }

    /**
     * Get the learned specializations (smithmagic)
     */
    public List<GameJob> specializations() {
        return all().stream().filter(job -> job.job().specialization()).collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * Add a learned job
     */
    public void add(GameJob job) {
        jobs.put(job.job(), job);
    }

    /**
     * Remove a job
     *
     * @return The removed job, or null if the job is not learned
     */
    public @Nullable GameJob remove(Job job) {
        return jobs.remove(job);
    }

    /**
     * The total pods bonus given by the jobs
     *
     * @see GameJob#podsBonus()
     */
    public @NonNegative int podsBonus() {
        int bonus = 0;

        for (GameJob job : all()) {
            bonus += job.podsBonus();
        }

        return bonus;
    }
}
