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

package fr.quatrevieux.araknemu.game.handler.house;

import fr.quatrevieux.araknemu.core.network.exception.ErrorPacket;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.creature.ExplorationCreature;
import fr.quatrevieux.araknemu.game.exploration.house.HouseService;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.handler.AbstractExploringPacketHandler;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.house.KickFromHouseRequest;
import fr.quatrevieux.araknemu.network.game.out.basic.Noop;

/**
 * The owner puts a visitor out of its house
 */
public final class KickFromHouse extends AbstractExploringPacketHandler<KickFromHouseRequest> {
    private final HouseService service;

    public KickFromHouse(HouseService service) {
        this.service = service;
    }

    @Override
    public void handle(GameSession session, ExplorationPlayer exploration, KickFromHouseRequest packet) {
        final ExplorationMap map = exploration.map();

        if (map == null || !map.has(packet.playerId())) {
            throw new ErrorPacket(new Noop());
        }

        final ExplorationCreature visitor = map.creature(packet.playerId());

        if (!(visitor instanceof ExplorationPlayer) || !service.kick(exploration, (ExplorationPlayer) visitor)) {
            throw new ErrorPacket(new Noop());
        }
    }

    @Override
    public Class<KickFromHouseRequest> packet() {
        return KickFromHouseRequest.class;
    }
}
