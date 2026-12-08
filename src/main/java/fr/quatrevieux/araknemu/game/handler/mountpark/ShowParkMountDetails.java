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

package fr.quatrevieux.araknemu.game.handler.mountpark;

import fr.quatrevieux.araknemu.core.network.exception.ErrorPacket;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.handler.AbstractExploringPacketHandler;
import fr.quatrevieux.araknemu.game.mountpark.ParkMount;
import fr.quatrevieux.araknemu.game.mountpark.ParkMountService;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.mountpark.ParkMountDetailsRequest;
import fr.quatrevieux.araknemu.network.game.out.basic.Noop;
import fr.quatrevieux.araknemu.network.game.out.mount.MountDetails;

/**
 * Show the details of a mount displayed into the current mount park
 */
public final class ShowParkMountDetails extends AbstractExploringPacketHandler<ParkMountDetailsRequest> {
    private final ParkMountService service;

    public ShowParkMountDetails(ParkMountService service) {
        this.service = service;
    }

    @Override
    public void handle(GameSession session, ExplorationPlayer exploration, ParkMountDetailsRequest packet) {
        final ExplorationMap map = exploration.map();

        if (map == null) {
            throw new ErrorPacket(new Noop());
        }

        for (ParkMount mount : service.byMap(map.id())) {
            if (mount.id() == packet.spriteId()) {
                exploration.send(new MountDetails(mount.mount()));
                return;
            }
        }

        throw new ErrorPacket(new Noop());
    }

    @Override
    public Class<ParkMountDetailsRequest> packet() {
        return ParkMountDetailsRequest.class;
    }
}
