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

package fr.quatrevieux.araknemu.game.listener.party;

import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.game.handler.event.Disconnected;
import fr.quatrevieux.araknemu.game.party.PartyService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;

/**
 * The player leaves its party when it's disconnected
 */
public final class LeavePartyOnDisconnect implements Listener<Disconnected> {
    private final PartyService service;
    private final GamePlayer player;

    public LeavePartyOnDisconnect(PartyService service, GamePlayer player) {
        this.service = service;
        this.player = player;
    }

    @Override
    public void on(Disconnected event) {
        service.leave(player);
    }

    @Override
    public Class<Disconnected> event() {
        return Disconnected.class;
    }
}
