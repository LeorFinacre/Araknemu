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

import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.party.Party;
import fr.quatrevieux.araknemu.game.party.PartyService;
import fr.quatrevieux.araknemu.game.party.event.PartyJoined;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.network.game.out.party.PartyCreated;
import fr.quatrevieux.araknemu.network.game.out.party.PartyLeader;
import fr.quatrevieux.araknemu.network.game.out.party.PartyMembers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SendPartyJoinedTest extends GameBaseCase {
    private GamePlayer player;
    private GamePlayer other;
    private Party party;
    private SendPartyJoined listener;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        player = gamePlayer(true);
        other = makeOtherPlayer();
        party = container.get(PartyService.class).join(player, other);
        listener = new SendPartyJoined(player);
        requestStack.clear();
    }

    @Test
    void event() {
        assertEquals(PartyJoined.class, listener.event());
    }

    @Test
    void on() {
        listener.on(new PartyJoined(party));

        requestStack.assertAll(
            new PartyCreated("Bob"),
            new PartyLeader(player.id()),
            PartyMembers.add(party.members())
        );
    }
}
