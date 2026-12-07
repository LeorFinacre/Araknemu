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

package fr.quatrevieux.araknemu.game.handler.house;

import fr.quatrevieux.araknemu.core.network.exception.ErrorPacket;
import fr.quatrevieux.araknemu.core.network.parser.ParsePacketException;
import fr.quatrevieux.araknemu.data.living.entity.account.Account;
import fr.quatrevieux.araknemu.data.living.entity.account.AccountBank;
import fr.quatrevieux.araknemu.data.living.entity.account.HouseOwner;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.house.HouseService;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.network.game.in.house.KickFromHouseRequest;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class KickFromHouseTest extends GameBaseCase {
    private KickFromHouse handler;
    private ExplorationPlayer player;
    private ExplorationPlayer visitor;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushHouses().use(HouseOwner.class).use(Account.class).use(AccountBank.class);

        player = explorationPlayer();
        dataSet.push(new HouseOwner(67, container.get(GameConfiguration.class).id(), player.account().id(), 0, ""));
        container.get(HouseService.class).init(container.get(Logger.class));

        handler = new KickFromHouse(container.get(HouseService.class));
        player.changeMap(container.get(ExplorationMapService.class).load(10342), 200);
        visitor = makeOtherExplorationPlayer();
        visitor.changeMap(player.map(), 210);
        requestStack.clear();
    }

    @Test
    void parse() {
        KickFromHouseRequest.Parser parser = new KickFromHouseRequest.Parser();

        assertEquals("hQ", parser.code());
        assertEquals(12, parser.parse("12").playerId());
        assertThrows(ParsePacketException.class, () -> parser.parse("a"));
    }

    @Test
    void handle() {
        handler.handle(session, player, new KickFromHouseRequest(visitor.id()));

        assertEquals(10300, visitor.position().map());
        assertEquals(KickFromHouseRequest.class, handler.packet());
    }

    @Test
    void handleInvalidTarget() {
        assertThrows(ErrorPacket.class, () -> handler.handle(session, player, new KickFromHouseRequest(404)));
        assertThrows(ErrorPacket.class, () -> handler.handle(session, player, new KickFromHouseRequest(player.id())));
    }
}
