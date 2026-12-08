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
import fr.quatrevieux.araknemu.game.party.Party;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.network.game.in.party.AcceptPartyInvitation;
import fr.quatrevieux.araknemu.network.game.out.party.PartyCreated;
import fr.quatrevieux.araknemu.network.game.out.party.PartyInvitationAccepted;
import fr.quatrevieux.araknemu.network.game.out.party.PartyInvitationError;
import fr.quatrevieux.araknemu.network.game.out.party.PartyLeader;
import fr.quatrevieux.araknemu.network.game.out.party.PartyMembers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;

class JoinPartyTest extends PartyHandlerTestCase {
    private ExplorationPlayer other;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        other = makeOtherExplorationPlayer();
    }

    @Test
    void acceptShouldCreateParty() throws Exception {
        invitedByOther();

        handlePacket(new AcceptPartyInvitation());

        Party party = service.get(player.player());

        assertSame(party, service.get(other.player()));
        assertSame(other.player(), party.leader());
        assertEquals(Arrays.asList(other.player(), player.player()), party.members());
        assertFalse(player.interactions().interacting());
        assertFalse(other.interactions().interacting());

        requestStack.assertAll(
            new PartyInvitationAccepted(),
            new PartyCreated("Other"),
            new PartyLeader(other.id()),
            PartyMembers.add(party.members())
        );

        stackOf(other.player()).assertAll(
            new PartyInvitationAccepted(),
            new PartyCreated("Other"),
            new PartyLeader(other.id()),
            PartyMembers.add(party.members())
        );
    }

    @Test
    void acceptShouldJoinExistingParty() throws Exception {
        Party party = service.join(other.player(), makeSimpleGamePlayer(10));
        invitedByOther();

        handlePacket(new AcceptPartyInvitation());

        assertSame(party, service.get(player.player()));
        assertEquals(3, party.size());

        requestStack.assertAll(
            new PartyInvitationAccepted(),
            new PartyCreated("Other"),
            new PartyLeader(other.id()),
            PartyMembers.add(party.members())
        );

        stackOf(other.player()).assertAll(
            new PartyInvitationAccepted(),
            PartyMembers.add(player.player())
        );
    }


    @Test
    void acceptWhenTargetHasJoinedAnotherParty() throws Exception {
        invitedByOther();

        GamePlayer otherLeader = makeSimpleGamePlayer(10);
        Party otherParty = service.join(otherLeader, player.player());
        requestStack.clear();

        handlePacket(new AcceptPartyInvitation());

        assertSame(otherParty, service.get(player.player()));
        assertFalse(service.inParty(other.player()));
        requestStack.assertAll(new PartyInvitationAccepted());
        stackOf(other.player()).assertAll(new PartyInvitationAccepted(), PartyInvitationError.alreadyInParty());
    }

    private void invitedByOther() throws Exception {
        other.interactions().start(new PartyInvitationHandler(service).invitation(other, player));
        requestStack.clear();
        stackOf(other.player()).clear();
    }
}
