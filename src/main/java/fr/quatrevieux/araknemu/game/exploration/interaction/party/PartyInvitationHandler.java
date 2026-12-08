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

package fr.quatrevieux.araknemu.game.exploration.interaction.party;

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.request.Invitation;
import fr.quatrevieux.araknemu.game.exploration.interaction.request.InvitationHandler;
import fr.quatrevieux.araknemu.game.exploration.interaction.request.RequestDialog;
import fr.quatrevieux.araknemu.game.exploration.interaction.request.TargetRequestDialog;
import fr.quatrevieux.araknemu.game.party.Party;
import fr.quatrevieux.araknemu.game.party.PartyException;
import fr.quatrevieux.araknemu.game.party.PartyService;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import fr.quatrevieux.araknemu.network.game.out.party.PartyInvitationAccepted;
import fr.quatrevieux.araknemu.network.game.out.party.PartyInvitationError;
import fr.quatrevieux.araknemu.network.game.out.party.PartyInvitationRefused;
import fr.quatrevieux.araknemu.network.game.out.party.PartyInvitationSent;

/**
 * Handle invitation of a player into a party
 * Any member of a party can invite a new player
 */
public final class PartyInvitationHandler implements InvitationHandler {
    private final PartyService service;

    public PartyInvitationHandler(PartyService service) {
        this.service = service;
    }

    @Override
    public boolean check(Invitation invitation) {
        final ExplorationPlayer initiator = invitation.initiator();
        final ExplorationPlayer target = invitation.target();

        if (initiator.id() == target.id() || target.interactions().busy()) {
            initiator.send(Error.cantDoOnCurrentState());
            return false;
        }

        if (service.inParty(target.player())) {
            initiator.send(PartyInvitationError.alreadyInParty());
            return false;
        }

        final Party party = service.get(initiator.player());

        if (party != null && party.full()) {
            initiator.send(PartyInvitationError.full());
            return false;
        }

        return true;
    }

    @Override
    public void acknowledge(Invitation invitation) {
        invitation.send(new PartyInvitationSent(invitation.initiator().player().name(), invitation.target().player().name()));
    }

    @Override
    public void refuse(Invitation invitation, RequestDialog dialog) {
        invitation.send(new PartyInvitationRefused());
    }

    @Override
    public void accept(Invitation invitation, TargetRequestDialog dialog) {
        invitation.send(new PartyInvitationAccepted());

        try {
            service.join(invitation.initiator().player(), invitation.target().player());
        } catch (PartyException e) {
            invitation.initiator().send(e.reason() == PartyException.Reason.FULL ? PartyInvitationError.full() : PartyInvitationError.alreadyInParty());
        }
    }

    @Override
    public RequestDialog initiatorDialog(Invitation invitation) {
        return new PartyInviterDialog(invitation);
    }

    @Override
    public TargetRequestDialog targetDialog(Invitation invitation) {
        return new PartyInvitedDialog(invitation);
    }
}
