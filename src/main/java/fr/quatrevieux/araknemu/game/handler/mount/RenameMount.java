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
import fr.quatrevieux.araknemu.network.game.in.mount.RenameMountRequest;
import fr.quatrevieux.araknemu.network.game.out.basic.Noop;
import fr.quatrevieux.araknemu.network.game.out.mount.MountName;

/**
 * Rename the equipped mount
 */
public final class RenameMount extends AbstractExploringPacketHandler<RenameMountRequest> {
    private final MountService service;

    public RenameMount(MountService service) {
        this.service = service;
    }

    @Override
    public void handle(GameSession session, ExplorationPlayer exploration, RenameMountRequest packet) {
        final GameMount mount = exploration.player().mount();

        if (mount == null) {
            throw new ErrorPacket(new Noop());
        }

        final String name = packet.name().replaceAll("[^\\p{L}\\p{N} '-]", "").trim();

        if (name.length() > 20) {
            throw new ErrorPacket(new Noop());
        }

        mount.entity().setName(name);
        service.save(mount);
        exploration.send(new MountName(name));
    }

    @Override
    public Class<RenameMountRequest> packet() {
        return RenameMountRequest.class;
    }
}
