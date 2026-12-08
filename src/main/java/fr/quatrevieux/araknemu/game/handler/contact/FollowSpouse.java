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

package fr.quatrevieux.araknemu.game.handler.contact;

import fr.quatrevieux.araknemu.game.handler.AbstractPlayingPacketHandler;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.spouse.SpouseJoinService;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.contact.SpouseCompassRequest;

/**
 * Start or stop following the spouse with the compass
 */
public final class FollowSpouse extends AbstractPlayingPacketHandler<SpouseCompassRequest> {
    private final SpouseJoinService service;

    public FollowSpouse(SpouseJoinService service) {
        this.service = service;
    }

    @Override
    protected void handle(GameSession session, GamePlayer player, SpouseCompassRequest packet) {
        if (packet.follow()) {
            service.follow(player);
        } else {
            service.unfollow(player);
        }
    }

    @Override
    public Class<SpouseCompassRequest> packet() {
        return SpouseCompassRequest.class;
    }
}
