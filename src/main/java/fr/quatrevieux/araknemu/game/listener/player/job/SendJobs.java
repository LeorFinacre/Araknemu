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

package fr.quatrevieux.araknemu.game.listener.player.job;

import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.game.job.GameJob;
import fr.quatrevieux.araknemu.game.job.JobService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.event.GameJoined;
import fr.quatrevieux.araknemu.network.game.out.job.JobOptions;
import fr.quatrevieux.araknemu.network.game.out.job.JobSkills;
import fr.quatrevieux.araknemu.network.game.out.job.JobToolEquipped;
import fr.quatrevieux.araknemu.network.game.out.job.JobXp;

/**
 * Send the learned jobs when the player joins the game
 */
public final class SendJobs implements Listener<GameJoined> {
    private final GamePlayer player;
    private final JobService service;

    public SendJobs(GamePlayer player, JobService service) {
        this.player = player;
        this.service = service;
    }

    @Override
    public void on(GameJoined event) {
        if (player.jobs().all().isEmpty()) {
            return;
        }

        player.send(new JobSkills(player.jobs().all()));
        player.send(new JobXp(player.jobs().all()));

        int index = 0;

        for (GameJob job : player.jobs().all()) {
            player.send(new JobOptions(index++, job));
        }

        final GameJob current = service.currentJob(player);

        if (current != null) {
            player.send(new JobToolEquipped(current));
        }
    }

    @Override
    public Class<GameJoined> event() {
        return GameJoined.class;
    }
}
