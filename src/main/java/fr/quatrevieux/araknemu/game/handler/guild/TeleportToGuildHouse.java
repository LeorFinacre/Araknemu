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
import fr.quatrevieux.araknemu.game.exploration.house.GuildHouseService;
import fr.quatrevieux.araknemu.game.handler.AbstractExploringPacketHandler;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.guild.TeleportToGuildHouseRequest;
import fr.quatrevieux.araknemu.network.game.out.basic.Noop;

/**
 * Teleport to a house shared with the guild, using a guild hearth potion
 */
public final class TeleportToGuildHouse extends AbstractExploringPacketHandler<TeleportToGuildHouseRequest> {
    private final GuildHouseService service;

    public TeleportToGuildHouse(GuildHouseService service) {
        this.service = service;
    }

    @Override
    public void handle(GameSession session, ExplorationPlayer exploration, TeleportToGuildHouseRequest packet) {
        if (exploration.interactions().busy() || !service.teleportToGuildHouse(exploration, packet.houseId())) {
            throw new ErrorPacket(new Noop());
        }
    }

    @Override
    public Class<TeleportToGuildHouseRequest> packet() {
        return TeleportToGuildHouseRequest.class;
    }
}
