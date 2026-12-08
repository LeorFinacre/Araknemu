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

package fr.quatrevieux.araknemu.network.game.out.party;

import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PartyMembersTest extends GameBaseCase {
    @Test
    void add() throws Exception {
        GamePlayer player = gamePlayer(true);

        assertEquals("PM+1;Bob;10;123;456;789;,,,,;295,295;50;" + player.properties().characteristics().initiative() + ";" + player.properties().characteristics().discernment() + ";0", PartyMembers.add(player).toString());
    }

    @Test
    void addMultiple() throws Exception {
        GamePlayer player = gamePlayer(true);
        GamePlayer other = makeOtherPlayer();

        String packet = PartyMembers.add(Arrays.asList(player, other)).toString();

        assertEquals(PartyMembers.add(player) + "|" + PartyMembers.add(other).toString().substring(3), packet);
    }

    @Test
    void remove() {
        assertEquals("PM-42", PartyMembers.remove(42).toString());
    }

    @Test
    void update() throws Exception {
        GamePlayer player = gamePlayer(true);

        assertEquals("PM~" + PartyMembers.add(player).toString().substring(3), PartyMembers.update(player).toString());
    }
}
