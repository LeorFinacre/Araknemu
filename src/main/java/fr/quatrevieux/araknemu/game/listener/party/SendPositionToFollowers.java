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
import fr.quatrevieux.araknemu.game.exploration.event.MapJoined;
import fr.quatrevieux.araknemu.game.party.Party;
import fr.quatrevieux.araknemu.game.party.PartyService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.network.game.out.info.Compass;

/**
 * Update the compass of the members which follow the player when it joins a new map
 */
public final class SendPositionToFollowers implements Listener<MapJoined> {
    private final GamePlayer player;
    private final PartyService service;

    public SendPositionToFollowers(GamePlayer player, PartyService service) {
        this.player = player;
        this.service = service;
    }

    @Override
    public void on(MapJoined event) {
        final Party party = service.get(player);

        if (party == null) {
            return;
        }

        final Compass compass = new Compass(event.map().geolocation());

        for (GamePlayer follower : party.followers(player)) {
            follower.send(compass);
        }
    }

    @Override
    public Class<MapJoined> event() {
        return MapJoined.class;
    }
}
