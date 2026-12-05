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

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.house.HouseCodeDialog;
import fr.quatrevieux.araknemu.game.handler.AbstractExploringPacketHandler;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.house.LeaveKeyCode;

/**
 * Close the house code dialog
 */
public final class CloseKeyCode extends AbstractExploringPacketHandler<LeaveKeyCode> {
    @Override
    public void handle(GameSession session, ExplorationPlayer exploration, LeaveKeyCode packet) {
        // The client may send this packet after the dialog is closed by the server
        if (exploration.interactions().is(HouseCodeDialog.class)) {
            exploration.interactions().remove().stop();
        }
    }

    @Override
    public Class<LeaveKeyCode> packet() {
        return LeaveKeyCode.class;
    }
}
