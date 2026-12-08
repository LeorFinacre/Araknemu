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
import fr.quatrevieux.araknemu.game.party.PartyService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.characteristic.event.LifeChanged;
import fr.quatrevieux.araknemu.network.game.out.party.PartyMembers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SendPartyMemberUpdatedTest extends GameBaseCase {
    private PartyService service;
    private GamePlayer player;
    private GamePlayer other;
    private SendPartyMemberUpdated subscriber;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        service = container.get(PartyService.class);
        player = gamePlayer(true);
        other = makeOtherPlayer();
        subscriber = new SendPartyMemberUpdated(other, service);
        requestStack.clear();
    }

    @Test
    void listeners() {
        assertEquals(4, subscriber.listeners().length);
        assertEquals(LifeChanged.class, subscriber.listeners()[0].event());
    }

    @Test
    void notInParty() {
        subscriber.listeners()[0].on(new LifeChanged(10, 5));

        requestStack.assertEmpty();
    }

    @Test
    void shouldSendTheUpdatedMemberToTheParty() {
        service.join(other, player);
        requestStack.clear();

        subscriber.listeners()[0].on(new LifeChanged(10, 5));

        requestStack.assertLast(PartyMembers.update(other));
    }

    @Test
    void functionalLifeChanged() {
        service.join(other, player);
        player.dispatcher().register(new SendPartyMemberUpdated(player, service));
        requestStack.clear();

        player.properties().life().set(10);
        requestStack.assertOne(PartyMembers.update(player));
    }
}
