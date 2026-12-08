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

package fr.quatrevieux.araknemu.game.handler.contact;

import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.player.spouse.SpouseJoinService;
import fr.quatrevieux.araknemu.network.game.in.contact.JoinSpouseRequest;
import fr.quatrevieux.araknemu.network.game.in.contact.SpouseCompassRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SpouseHandlersTest extends GameBaseCase {
    private SpouseJoinService service;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        service = Mockito.mock(SpouseJoinService.class);
    }

    @Test
    void join() throws Exception {
        ExplorationPlayer player = explorationPlayer();
        JoinSpouse handler = new JoinSpouse(service);

        handler.handle(session, new JoinSpouseRequest());

        Mockito.verify(service).join(player);
        assertEquals(JoinSpouseRequest.class, handler.packet());
    }

    @Test
    void compass() throws Exception {
        gamePlayer(true);
        FollowSpouse handler = new FollowSpouse(service);

        handler.handle(session, new SpouseCompassRequest(true));
        Mockito.verify(service).follow(session.player());

        handler.handle(session, new SpouseCompassRequest(false));
        Mockito.verify(service).unfollow(session.player());

        assertEquals(SpouseCompassRequest.class, handler.packet());
    }
}
