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

package fr.quatrevieux.araknemu.network.game.out.contact;

import fr.quatrevieux.araknemu.data.living.entity.player.Player;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SpouseInformationTest extends GameBaseCase {
    @Test
    void online() throws Exception {
        GamePlayer player = gamePlayer(true);

        assertEquals("FSBob|10|123|456|789|10540|50|0|0", SpouseInformation.online(player, false).toString());
        assertEquals("FSBob|10|123|456|789|10540|50|0|1", SpouseInformation.online(player, true).toString());
    }

    @Test
    void offline() throws Exception {
        Player player = dataSet.createPlayer(5);

        assertEquals("FSPLAYER_5|90|-1|-1|-1||", SpouseInformation.offline(player).toString());
    }
}
