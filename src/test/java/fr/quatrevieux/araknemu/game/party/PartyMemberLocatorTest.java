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

package fr.quatrevieux.araknemu.game.party;

import fr.quatrevieux.araknemu.data.value.Geolocation;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PartyMemberLocatorTest extends GameBaseCase {
    private PartyMemberLocator locator;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        locator = container.get(PartyMemberLocator.class);
    }

    @Test
    void exploring() throws Exception {
        ExplorationPlayer player = explorationPlayer();

        assertEquals(new Geolocation(-4, 3), locator.geolocation(player.player()));
    }

    @Test
    void notExploring() throws Exception {
        explorationPlayer(); // push maps
        GamePlayer other = makeOtherPlayer();

        assertEquals(new Geolocation(-51, 10), locator.geolocation(other));
    }
}
