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
import fr.quatrevieux.araknemu.game.party.PartyMemberLocator;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.network.game.in.party.LocateMembersRequest;
import fr.quatrevieux.araknemu.network.game.out.party.PartyMembersLocation;
import org.junit.jupiter.api.Test;

class LocateMembersTest extends PartyHandlerTestCase {
    @Test
    void notInParty() throws Exception {
        handlePacket(new LocateMembersRequest());

        requestStack.assertEmpty();
    }

    @Test
    void locate() throws Exception {
        GamePlayer other = makeOtherPlayer();
        Party party = service.join(player.player(), other);
        requestStack.clear();

        handlePacket(new LocateMembersRequest());

        requestStack.assertAll(new PartyMembersLocation(party.members(), container.get(PartyMemberLocator.class)));
    }
}
