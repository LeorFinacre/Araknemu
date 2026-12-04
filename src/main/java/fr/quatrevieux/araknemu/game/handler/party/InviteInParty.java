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

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.party.PartyInvitationHandler;
import fr.quatrevieux.araknemu.game.handler.AbstractExploringPacketHandler;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.PlayerService;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.party.PartyInvitationRequest;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import fr.quatrevieux.araknemu.network.game.out.party.PartyInvitationError;

/**
 * Invite a player into the party
 */
public final class InviteInParty extends AbstractExploringPacketHandler<PartyInvitationRequest> {
    private final PlayerService playerService;
    private final PartyInvitationHandler invitationHandler;

    public InviteInParty(PlayerService playerService, PartyInvitationHandler invitationHandler) {
        this.playerService = playerService;
        this.invitationHandler = invitationHandler;
    }

    @Override
    public void handle(GameSession session, ExplorationPlayer exploration, PartyInvitationRequest packet) {
        if (exploration.interactions().busy()) {
            exploration.send(Error.cantDoOnCurrentState());
            return;
        }

        if (!playerService.isOnline(packet.name())) {
            exploration.send(PartyInvitationError.notFound(packet.name()));
            return;
        }

        final GamePlayer target = playerService.get(packet.name());

        if (!target.isExploring()) {
            exploration.send(Error.cantDoOnCurrentState());
            return;
        }

        exploration.interactions().start(invitationHandler.invitation(exploration, target.exploration()));
    }

    @Override
    public Class<PartyInvitationRequest> packet() {
        return PartyInvitationRequest.class;
    }
}
