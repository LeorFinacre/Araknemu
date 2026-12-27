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

package fr.quatrevieux.araknemu.game.handler.alignment;

import fr.quatrevieux.araknemu.game.conquest.ConquestWorldViewers;
import fr.quatrevieux.araknemu.game.handler.AbstractPlayingPacketHandler;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.alignment.ConquestWorldRequest;

/**
 * Send the conquest state of the world when the "World" tab of the conquest panel is opened
 * While the tab is open, the state is sent again on each change, until the tab is closed
 *
 * @see ConquestWorldViewers
 */
public final class SendConquestWorld extends AbstractPlayingPacketHandler<ConquestWorldRequest> {
    private final ConquestWorldViewers viewers;

    public SendConquestWorld(ConquestWorldViewers viewers) {
        this.viewers = viewers;
    }

    @Override
    protected void handle(GameSession session, GamePlayer player, ConquestWorldRequest packet) {
        if (packet.join()) {
            viewers.join(player);
        } else {
            viewers.leave(player);
        }
    }

    @Override
    public Class<ConquestWorldRequest> packet() {
        return ConquestWorldRequest.class;
    }
}
