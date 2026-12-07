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

package fr.quatrevieux.araknemu.game.handler.job;

import fr.quatrevieux.araknemu.core.network.exception.ErrorPacket;
import fr.quatrevieux.araknemu.game.handler.AbstractPlayingPacketHandler;
import fr.quatrevieux.araknemu.game.job.GameJob;
import fr.quatrevieux.araknemu.game.job.JobService;
import fr.quatrevieux.araknemu.game.job.craft.CraftPublicModeService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.job.ChangeJobOptions;
import fr.quatrevieux.araknemu.network.game.out.basic.Noop;

/**
 * Change the crafter options of a job
 */
public final class SetJobOptions extends AbstractPlayingPacketHandler<ChangeJobOptions> {
    private final JobService jobService;
    private final CraftPublicModeService publicModeService;

    public SetJobOptions(JobService jobService, CraftPublicModeService publicModeService) {
        this.jobService = jobService;
        this.publicModeService = publicModeService;
    }

    @Override
    public void handle(GameSession session, GamePlayer player, ChangeJobOptions packet) {
        final GameJob job = player.jobs().byIndex(packet.index());

        if (job == null) {
            throw new ErrorPacket(new Noop());
        }

        jobService.changeOptions(player, job, packet.options(), packet.minSlots());

        if (player.isExploring()) {
            publicModeService.book().update(player.exploration());
        }
    }

    @Override
    public Class<ChangeJobOptions> packet() {
        return ChangeJobOptions.class;
    }
}
