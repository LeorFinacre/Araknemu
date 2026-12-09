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

package fr.quatrevieux.araknemu.game.handler.guild;

import fr.quatrevieux.araknemu.core.network.exception.ErrorPacket;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.mountpark.MountParkService;
import fr.quatrevieux.araknemu.game.handler.AbstractExploringPacketHandler;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.guild.TeleportToGuildParkRequest;
import fr.quatrevieux.araknemu.network.game.out.basic.Noop;

/**
 * Teleport to a mount park of the guild, using a guild park potion
 */
public final class TeleportToGuildPark extends AbstractExploringPacketHandler<TeleportToGuildParkRequest> {
    private final MountParkService service;

    public TeleportToGuildPark(MountParkService service) {
        this.service = service;
    }

    @Override
    public void handle(GameSession session, ExplorationPlayer exploration, TeleportToGuildParkRequest packet) {
        if (exploration.interactions().busy() || !service.teleportToGuildPark(exploration, packet.mapId())) {
            throw new ErrorPacket(new Noop());
        }
    }

    @Override
    public Class<TeleportToGuildParkRequest> packet() {
        return TeleportToGuildParkRequest.class;
    }
}
