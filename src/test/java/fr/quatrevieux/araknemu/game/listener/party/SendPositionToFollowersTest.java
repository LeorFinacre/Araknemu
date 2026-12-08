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
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.event.MapJoined;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.party.PartyService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.network.game.out.info.Compass;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SendPositionToFollowersTest extends GameBaseCase {
    private PartyService service;
    private GamePlayer leader;
    private ExplorationPlayer follower;
    private SendPositionToFollowers listener;
    private ExplorationMap map;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        service = container.get(PartyService.class);
        follower = explorationPlayer();
        leader = makeOtherPlayer();
        listener = new SendPositionToFollowers(leader, service);
        map = container.get(ExplorationMapService.class).load(10340);
        requestStack.clear();
    }

    @Test
    void event() {
        assertEquals(MapJoined.class, listener.event());
    }

    @Test
    void notInParty() {
        listener.on(new MapJoined(map));

        requestStack.assertEmpty();
    }

    @Test
    void noFollowers() {
        service.join(leader, follower.player());
        requestStack.clear();

        listener.on(new MapJoined(map));

        requestStack.assertEmpty();
    }

    @Test
    void shouldSendCompassToFollowers() {
        service.join(leader, follower.player());
        service.follow(follower.player(), leader.id());
        requestStack.clear();

        listener.on(new MapJoined(map));

        requestStack.assertAll(new Compass(map.geolocation()));
    }
}
