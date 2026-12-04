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
import fr.quatrevieux.araknemu.network.game.in.party.LeavePartyRequest;
import fr.quatrevieux.araknemu.network.game.out.info.Error;

/**
 * Leave the party, or kick a member if the player is the party leader
 * Can be performed during a fight
 */
public final class LeaveParty extends AbstractPlayingPacketHandler<LeavePartyRequest> {
    private final PartyService service;

    public LeaveParty(PartyService service) {
        this.service = service;
    }

    @Override
    protected void handle(GameSession session, GamePlayer player, LeavePartyRequest packet) {
        if (packet.isKick() && packet.memberId() != player.id()) {
            try {
                service.kick(player, packet.memberId());
            } catch (PartyException e) {
                session.send(Error.cantDoOnCurrentState());
            }
        } else {
            service.leave(player);
        }
    }

    @Override
    public Class<LeavePartyRequest> packet() {
        return LeavePartyRequest.class;
    }
}
