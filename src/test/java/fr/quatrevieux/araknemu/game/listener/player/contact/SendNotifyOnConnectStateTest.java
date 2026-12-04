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

package fr.quatrevieux.araknemu.game.listener.player.contact;

import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.event.GameJoined;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SendNotifyOnConnectStateTest extends GameBaseCase {
    @Test
    void onGameJoined() throws Exception {
        GamePlayer player = gamePlayer();
        SendNotifyOnConnectState listener = new SendNotifyOnConnectState(player);

        listener.on(new GameJoined());
        requestStack.assertLast("FO+");

        player.contacts().setNotifyOnConnect(false);
        listener.on(new GameJoined());
        requestStack.assertLast("FO-");
    }

    @Test
    void event() throws Exception {
        assertEquals(GameJoined.class, new SendNotifyOnConnectState(gamePlayer()).event());
    }
}
