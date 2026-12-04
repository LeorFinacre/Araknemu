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
import fr.quatrevieux.araknemu.network.game.in.party.RefusePartyInvitation;
import fr.quatrevieux.araknemu.network.game.out.party.PartyInvitationRefused;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;

class DeclinePartyInvitationTest extends PartyHandlerTestCase {
    @Test
    void refuseByTarget() throws Exception {
        ExplorationPlayer other = makeOtherExplorationPlayer();
        other.interactions().start(new PartyInvitationHandler(service).invitation(other, player));
        requestStack.clear();

        handlePacket(new RefusePartyInvitation());

        assertFalse(player.interactions().interacting());
        assertFalse(other.interactions().interacting());
        assertFalse(service.inParty(player.player()));
        requestStack.assertLast(new PartyInvitationRefused());
        stackOf(other.player()).assertLast(new PartyInvitationRefused());
    }

    @Test
    void cancelByInviter() throws Exception {
        ExplorationPlayer other = makeOtherExplorationPlayer();
        player.interactions().start(new PartyInvitationHandler(service).invitation(player, other));
        requestStack.clear();

        handlePacket(new RefusePartyInvitation());

        assertFalse(player.interactions().interacting());
        assertFalse(other.interactions().interacting());
        requestStack.assertLast(new PartyInvitationRefused());
        stackOf(other.player()).assertLast(new PartyInvitationRefused());
    }
}
