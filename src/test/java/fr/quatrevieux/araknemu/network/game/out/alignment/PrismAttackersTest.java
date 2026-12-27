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
import fr.quatrevieux.araknemu.game.conquest.GamePrism;
import fr.quatrevieux.araknemu.game.fight.FightBaseCase;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PrismAttackersTest extends FightBaseCase {
    @Test
    void generate() throws Exception {
        final GamePrism prism = new GamePrism(new Prism(5, 1, Alignment.BRAKMARIAN, 449, new Position(10340, 123), Instant.now()));
        final PlayerFighter fighter = makePlayerFighter(gamePlayer());
        final String prismId = Integer.toString(prism.id(), 36);

        assertEquals("Cp+" + prismId + "|1;Bob;50", PrismAttackers.add(prism, Collections.singleton(fighter)).toString());
        assertEquals("Cp-" + prismId + "|1", PrismAttackers.remove(prism, fighter).toString());
    }
}
