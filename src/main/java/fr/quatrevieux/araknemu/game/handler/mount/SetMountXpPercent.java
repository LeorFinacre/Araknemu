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

package fr.quatrevieux.araknemu.game.handler.mount;

import fr.quatrevieux.araknemu.core.network.exception.ErrorPacket;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.handler.AbstractExploringPacketHandler;
import fr.quatrevieux.araknemu.game.mount.GameMount;
import fr.quatrevieux.araknemu.game.mount.MountService;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.mount.MountXpPercentRequest;
import fr.quatrevieux.araknemu.network.game.out.basic.Noop;
import fr.quatrevieux.araknemu.network.game.out.mount.MountXpPercent;

/**
 * Change the percent of the experience given to the mount
 */
public final class SetMountXpPercent extends AbstractExploringPacketHandler<MountXpPercentRequest> {
    private final MountService service;

    public SetMountXpPercent(MountService service) {
        this.service = service;
    }

    @Override
    public void handle(GameSession session, ExplorationPlayer exploration, MountXpPercentRequest packet) {
        final GameMount mount = exploration.player().mount();

        if (mount == null) {
            throw new ErrorPacket(new Noop());
        }

        final int percent = Math.max(0, Math.min(GameMount.MAX_XP_PERCENT, packet.percent()));

        mount.entity().setXpPercent(percent);
        service.save(mount);
        exploration.send(new MountXpPercent(percent));
    }

    @Override
    public Class<MountXpPercentRequest> packet() {
        return MountXpPercentRequest.class;
    }
}
