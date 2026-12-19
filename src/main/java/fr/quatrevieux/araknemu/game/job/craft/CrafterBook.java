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

package fr.quatrevieux.araknemu.game.job.craft;

import fr.quatrevieux.araknemu.data.constant.Job;
import fr.quatrevieux.araknemu.data.world.entity.job.JobSkill;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.job.GameJob;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.PlayerService;
import fr.quatrevieux.araknemu.network.game.out.basic.Noop;
import fr.quatrevieux.araknemu.network.game.out.exchange.CrafterListEntry;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The craftsmen book : list of the crafters in public mode, by job
 * The players who read the book receive the changes of the crafters of the selected job
 */
public final class CrafterBook {
    private static final int NO_JOB = 0;

    private final CraftPublicModeService service;
    private final PlayerService playerService;
    private final Map<ExplorationPlayer, Integer> readers = new ConcurrentHashMap<>();
    private volatile @Nullable List<Integer> jobs;

    public CrafterBook(CraftPublicModeService service, PlayerService playerService) {
        this.service = service;
        this.playerService = playerService;
    }

    /**
     * Get the jobs which have craft skills
     */
    public List<Integer> jobs() {
        List<Integer> jobs = this.jobs;

        if (jobs == null) {
            final Set<Integer> ids = new TreeSet<>();

            for (JobSkill skill : service.craftService().skills()) {
                // The crafts without job (like "Concasser des ressources") have no crafter
                if (skill.jobId() != CraftService.NO_JOB) {
                    ids.add(skill.jobId());
                }
            }

            this.jobs = jobs = new ArrayList<>(ids);
        }

        return jobs;
    }

    /**
     * Start reading the book
     */
    public void open(ExplorationPlayer reader) {
        readers.put(reader, NO_JOB);
    }

    /**
     * Stop reading the book
     */
    public void close(ExplorationPlayer reader) {
        readers.remove(reader);
    }

    /**
     * Select a job, and send its crafters to the reader
     */
    public void select(ExplorationPlayer reader, int jobId) {
        if (!readers.containsKey(reader) || !jobs().contains(jobId)) {
            reader.send(new Noop());
            return;
        }

        readers.put(reader, jobId);

        boolean found = false;

        for (GamePlayer player : playerService.online()) {
            final CrafterListEntry entry = entry(player, jobId);

            if (entry != null) {
                reader.send(entry);
                found = true;
            }
        }

        // The client waits for a response : stop the waiting animation when there is no crafter
        if (!found) {
            reader.send(new Noop());
        }
    }

    /**
     * Send the new state of the crafter to the readers
     */
    public void update(ExplorationPlayer crafter) {
        for (Map.Entry<ExplorationPlayer, Integer> reader : readers.entrySet()) {
            final Job job = Job.byId(reader.getValue());

            if (job == null || !crafter.player().jobs().has(job)) {
                continue;
            }

            final CrafterListEntry entry = entry(crafter.player(), job.id());

            reader.getKey().send(entry != null ? entry : CrafterListEntry.removed(crafter.id(), job.id()));
        }
    }

    /**
     * The player is no longer on the map (disconnected or in fight) : remove it from the book
     */
    public void remove(ExplorationPlayer player) {
        readers.remove(player);

        for (Map.Entry<ExplorationPlayer, Integer> reader : readers.entrySet()) {
            final Job job = Job.byId(reader.getValue());

            if (job != null && player.player().jobs().has(job)) {
                reader.getKey().send(CrafterListEntry.removed(player.id(), job.id()));
            }
        }
    }

    /**
     * Get the entry of the crafter for the job
     *
     * @return The entry, or null if the player is not listed
     */
    private @Nullable CrafterListEntry entry(GamePlayer player, int jobId) {
        final Job job = Job.byId(jobId);

        if (job == null || !player.jobs().publicMode() || !player.isExploring()) {
            return null;
        }

        final GameJob gameJob = player.jobs().get(job);

        if (gameJob == null) {
            return null;
        }

        final List<Integer> skills = service.skills(player.exploration());
        final boolean inWorkshop = gameJob.skills().stream().anyMatch(skill -> skills.contains(skill.id()));

        return CrafterListEntry.added(player, gameJob, inWorkshop);
    }
}
