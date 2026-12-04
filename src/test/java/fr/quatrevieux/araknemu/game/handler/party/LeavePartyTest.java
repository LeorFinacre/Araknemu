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

import fr.quatrevieux.araknemu.game.party.Party;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.network.game.in.party.LeavePartyRequest;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import fr.quatrevieux.araknemu.network.game.out.party.PartyLeader;
import fr.quatrevieux.araknemu.network.game.out.party.PartyLeft;
import fr.quatrevieux.araknemu.network.game.out.party.PartyMembers;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LeavePartyTest extends PartyHandlerTestCase {
    @Test
    void leaveWithoutParty() throws Exception {
        handlePacket(new LeavePartyRequest(0));

        requestStack.assertEmpty();
    }

    @Test
    void leaveAsLeader() throws Exception {
        GamePlayer other = makeOtherPlayer();
        GamePlayer third = makeSimpleGamePlayer(10);
        Party party = service.join(player.player(), other);
        service.join(player.player(), third);
        requestStack.clear();
        stackOf(other).clear();

        handlePacket(new LeavePartyRequest(0));

        assertFalse(service.inParty(player.player()));
        assertSame(other, party.leader());
        requestStack.assertAll(new PartyLeft(null));
        stackOf(other).assertAll(PartyMembers.remove(player.id()), new PartyLeader(other.id()));
    }

    @Test
    void leaveWithOwnIdShouldNotBeAKick() throws Exception {
        GamePlayer other = makeOtherPlayer();
        service.join(player.player(), other);
        requestStack.clear();
        stackOf(other).clear();

        handlePacket(new LeavePartyRequest(player.id()));

        assertFalse(service.inParty(player.player()));
        assertFalse(service.inParty(other));
        requestStack.assertAll(new PartyLeft(null));
        stackOf(other).assertAll(new PartyLeft(null));
    }

    @Test
    void kick() throws Exception {
        GamePlayer other = makeOtherPlayer();
        GamePlayer third = makeSimpleGamePlayer(10);
        Party party = service.join(player.player(), other);
        service.join(player.player(), third);
        requestStack.clear();
        stackOf(other).clear();

        handlePacket(new LeavePartyRequest(other.id()));

        assertFalse(service.inParty(other));
        assertEquals(2, party.size());
        stackOf(other).assertAll(new PartyLeft(player.id()));
        requestStack.assertAll(PartyMembers.remove(other.id()));
    }

    @Test
    void kickNotLeader() throws Exception {
        GamePlayer other = makeOtherPlayer();
        service.join(other, player.player());
        requestStack.clear();

        handlePacket(new LeavePartyRequest(other.id()));

        assertTrue(service.inParty(other));
        requestStack.assertLast(Error.cantDoOnCurrentState());
    }
}
