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
import fr.quatrevieux.araknemu.game.handler.AbstractExploringPacketHandler;
import fr.quatrevieux.araknemu.game.mountpark.ParkItemService;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.mountpark.RemoveMountParkItem;
import fr.quatrevieux.araknemu.network.game.out.basic.Noop;

/**
 * Remove a breeding item placed into the mount park
 */
public final class RemoveParkItem extends AbstractExploringPacketHandler<RemoveMountParkItem> {
    private final ParkItemService service;

    public RemoveParkItem(ParkItemService service) {
        this.service = service;
    }

    @Override
    public void handle(GameSession session, ExplorationPlayer exploration, RemoveMountParkItem packet) {
        if (!service.remove(exploration, packet.cell())) {
            throw new ErrorPacket(new Noop());
        }
    }

    @Override
    public Class<RemoveMountParkItem> packet() {
        return RemoveMountParkItem.class;
    }
}
