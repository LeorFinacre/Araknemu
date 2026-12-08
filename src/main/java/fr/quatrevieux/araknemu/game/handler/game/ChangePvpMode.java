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

package fr.quatrevieux.araknemu.game.handler.game;

import fr.quatrevieux.araknemu.core.network.exception.ErrorPacket;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.handler.AbstractExploringPacketHandler;
import fr.quatrevieux.araknemu.game.player.alignment.PlayerAlignment;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.game.PvpModeRequest;
import fr.quatrevieux.araknemu.network.game.out.basic.Noop;
import fr.quatrevieux.araknemu.network.game.out.game.AskDisablePvp;

/**
 * Enable or disable the PvP mode (wings) of an aligned player
 */
public final class ChangePvpMode extends AbstractExploringPacketHandler<PvpModeRequest> {
    @Override
    public void handle(GameSession session, ExplorationPlayer exploration, PvpModeRequest packet) {
        final PlayerAlignment alignment = exploration.player().properties().alignment();

        if (!alignment.aligned()) {
            throw new ErrorPacket(new Noop());
        }

        final boolean changed = switch (packet.action()) {
            case ASK_DISABLE -> {
                session.send(new AskDisablePvp(alignment.disablePvpCost()));
                yield true;
            }
            case ENABLE -> alignment.enablePvp();
            case DISABLE -> alignment.disablePvp();
        };

        if (!changed) {
            throw new ErrorPacket(new Noop());
        }
    }

    @Override
    public Class<PvpModeRequest> packet() {
        return PvpModeRequest.class;
    }
}
