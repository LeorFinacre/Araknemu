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

package fr.quatrevieux.araknemu.network.game.out.alignment;

import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.living.entity.conquest.Prism;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.conquest.GamePrism;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PrismDefendersTest extends GameBaseCase {
    @Test
    void generate() throws Exception {
        final GamePrism prism = new GamePrism(new Prism(5, 1, Alignment.BRAKMARIAN, 449, new Position(10340, 123), Instant.now()));
        final GamePlayer player = gamePlayer();
        final GamePlayer other = makeOtherPlayer();
        final String prismId = Integer.toString(prism.id(), 36);

        final Map<GamePlayer, Boolean> defenders = new LinkedHashMap<>();
        defenders.put(player, false);
        defenders.put(other, true);

        assertEquals(
            "CP+" + prismId + "|1;Bob;10;50;3f;co;lx;0|2;Other;90;1;-1;-1;-1;1",
            PrismDefenders.add(prism, defenders).toString()
        );
        assertEquals("CP-" + prismId + "|2", PrismDefenders.remove(prism, other).toString());
    }
}
