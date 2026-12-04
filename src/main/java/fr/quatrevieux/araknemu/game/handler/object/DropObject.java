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

package fr.quatrevieux.araknemu.game.handler.object;

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.ground.GroundItemException;
import fr.quatrevieux.araknemu.game.exploration.ground.GroundItemService;
import fr.quatrevieux.araknemu.game.handler.AbstractExploringPacketHandler;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.object.ObjectDropRequest;
import fr.quatrevieux.araknemu.network.game.out.object.DropItemError;

/**
 * Drop an item of the inventory on the ground, around the player
 */
public final class DropObject extends AbstractExploringPacketHandler<ObjectDropRequest> {
    private final GroundItemService service;

    public DropObject(GroundItemService service) {
        this.service = service;
    }

    @Override
    public void handle(GameSession session, ExplorationPlayer exploration, ObjectDropRequest packet) {
        if (exploration.interactions().busy()) {
            session.send(DropItemError.cantDrop());
            return;
        }

        try {
            service.drop(exploration, packet.id(), packet.quantity());
        } catch (GroundItemException e) {
            session.send(e.reason() == GroundItemException.Reason.NO_FREE_CELL ? DropItemError.noFreeCell() : DropItemError.cantDrop());
        }
    }

    @Override
    public Class<ObjectDropRequest> packet() {
        return ObjectDropRequest.class;
    }
}
