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

package fr.quatrevieux.araknemu.game.handler.party;

import fr.quatrevieux.araknemu.game.handler.AbstractPlayingPacketHandler;
import fr.quatrevieux.araknemu.game.party.PartyException;
import fr.quatrevieux.araknemu.game.party.PartyService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.party.FollowMemberRequest;
import fr.quatrevieux.araknemu.network.game.out.party.PartyFollow;
import fr.quatrevieux.araknemu.network.game.out.party.PartyFollowError;

/**
 * Start or stop following a party member, for the player itself or for all members ("follow me all")
 * Can be performed during a fight
 */
public final class FollowMember extends AbstractPlayingPacketHandler<FollowMemberRequest> {
    private final PartyService service;

    public FollowMember(PartyService service) {
        this.service = service;
    }

    @Override
    protected void handle(GameSession session, GamePlayer player, FollowMemberRequest packet) {
        try {
            if (packet.all()) {
                handleAll(player, packet);
            } else if (packet.start()) {
                service.follow(player, packet.memberId());
            } else {
                service.unfollow(player);
            }
        } catch (PartyException e) {
            session.send(new PartyFollowError());
        }
    }

    private void handleAll(GamePlayer leader, FollowMemberRequest packet) {
        if (packet.start()) {
            service.followAll(leader, packet.memberId());
        } else {
            service.unfollowAll(leader, packet.memberId());
        }

        // The leader is the followed member ("follow me all") : it does not follow itself,
        // but its panel must know the state to display the "stop follow me all" action
        if (packet.memberId() == leader.id()) {
            leader.send(new PartyFollow(packet.start() ? leader.id() : null));
        }
    }

    @Override
    public Class<FollowMemberRequest> packet() {
        return FollowMemberRequest.class;
    }
}
