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

package fr.quatrevieux.araknemu.game.handler.basic;

import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.PlayerService;
import fr.quatrevieux.araknemu.network.game.in.basic.WhoIsRequest;
import fr.quatrevieux.araknemu.network.game.out.basic.WhoIsError;
import fr.quatrevieux.araknemu.network.game.out.basic.WhoIsResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class WhoIsTest extends GameBaseCase {
    private WhoIs handler;
    private ExplorationPlayer player;
    private ExplorationMapService mapService;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        mapService = container.get(ExplorationMapService.class);
        handler = new WhoIs(container.get(PlayerService.class), mapService);
        player = explorationPlayer();
        requestStack.clear();
    }

    @Test
    void self() throws Exception {
        handler.handle(session, new WhoIsRequest(""));

        requestStack.assertLast(new WhoIsResponse(
            player.player().account().pseudo(),
            "Bob",
            player.map().subArea().area().id()
        ));
    }

    @Test
    void byCharacterName() throws Exception {
        GamePlayer other = makeOtherPlayer();

        handler.handle(session, new WhoIsRequest("other"));

        requestStack.assertLast(new WhoIsResponse(
            other.account().pseudo(),
            "Other",
            mapService.load(other.position().map()).subArea().area().id()
        ));
    }

    @Test
    void byAccountPseudo() throws Exception {
        GamePlayer other = makeSimpleGamePlayer(10, server.createSession(), true);

        handler.handle(session, new WhoIsRequest("account_10"));

        requestStack.assertLast(new WhoIsResponse(
            "ACCOUNT_10",
            "PLAYER_10",
            mapService.load(other.position().map()).subArea().area().id()
        ));
    }

    @Test
    void notFound() throws Exception {
        handler.handle(session, new WhoIsRequest("NotFound"));

        requestStack.assertLast(new WhoIsError("NotFound"));
    }

    @Test
    void unknownMapShouldSendMinusOne() throws Exception {
        GamePlayer other = makeOtherPlayer();
        other.setPosition(new fr.quatrevieux.araknemu.data.value.Position(404, 0));

        handler.handle(session, new WhoIsRequest("Other"));

        requestStack.assertLast(new WhoIsResponse(other.account().pseudo(), "Other", -1));
    }
}
