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
import fr.quatrevieux.araknemu.game.handler.event.Disconnected;
import fr.quatrevieux.araknemu.game.party.Party;
import fr.quatrevieux.araknemu.game.party.PartyService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class LeavePartyOnDisconnectTest extends GameBaseCase {
    private PartyService service;
    private GamePlayer player;
    private LeavePartyOnDisconnect listener;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        service = container.get(PartyService.class);
        player = gamePlayer(true);
        listener = new LeavePartyOnDisconnect(service, player);
    }

    @Test
    void event() {
        assertEquals(Disconnected.class, listener.event());
    }

    @Test
    void onDisconnectWithoutParty() {
        listener.on(new Disconnected());

        assertFalse(service.inParty(player));
    }

    @Test
    void onDisconnect() throws Exception {
        GamePlayer other = makeOtherPlayer();
        GamePlayer third = makeSimpleGamePlayer(10);
        Party party = service.join(player, other);
        service.join(player, third);

        listener.on(new Disconnected());

        assertFalse(service.inParty(player));
        assertFalse(party.contains(player));
        assertEquals(2, party.size());
    }
}
