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

package fr.quatrevieux.araknemu.game.handler.game;

import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.player.energy.EnergyService;
import fr.quatrevieux.araknemu.network.game.in.game.FreeSoul;
import fr.quatrevieux.araknemu.network.out.ServerMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ReleaseSoulTest extends GameBaseCase {
    private ReleaseSoul handler;
    private ExplorationPlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        handler = new ReleaseSoul(container.get(EnergyService.class));
        player = explorationPlayer();
    }

    @Test
    void handleAliveShouldDoNothing() throws Exception {
        requestStack.clear();

        handler.handle(session, new FreeSoul());

        assertTrue(player.player().properties().energy().alive());
        requestStack.assertEmpty();
    }

    @Test
    void handleTomb() throws Exception {
        container.get(EnergyService.class).lose(player.player(), 10000);

        handler.handle(session, new FreeSoul());

        assertTrue(player.player().properties().energy().ghost());
        assertTrue(requestStack.channel.getMessages().stream().anyMatch(packet -> packet.toString().equals(ServerMessage.ghost().toString())));
    }
}
