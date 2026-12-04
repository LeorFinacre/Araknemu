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

import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.party.PartyService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.core.network.util.DummyChannel;
import org.junit.jupiter.api.BeforeEach;

import java.lang.reflect.Field;

/**
 * Base test case for party handlers
 */
abstract class PartyHandlerTestCase extends GameBaseCase {
    protected PartyService service;
    protected ExplorationPlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        service = container.get(PartyService.class);
        player = explorationPlayer();
        requestStack.clear();
    }

    /**
     * Get the packets sent to another player
     */
    protected SendingRequestStack stackOf(GamePlayer other) throws Exception {
        Field field = GamePlayer.class.getDeclaredField("session");
        field.setAccessible(true);

        return new SendingRequestStack((DummyChannel) ((GameSession) field.get(other)).channel());
    }
}
