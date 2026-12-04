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

package fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.emote;

import fr.quatrevieux.araknemu.data.constant.Emote;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LearnEmoteTest extends GameBaseCase {
    private ExplorationPlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushMaps().pushSubAreas().pushAreas();
        player = explorationPlayer();
        requestStack.clear();
    }

    @Test
    void getters() {
        LearnEmote action = new LearnEmote(282, Emote.FEAR);

        assertEquals(282, action.cell());
        assertSame(Emote.FEAR, action.emote());
    }

    @Test
    void performLearnEmote() {
        assertFalse(player.player().emotes().has(Emote.FEAR));

        new LearnEmote(282, Emote.FEAR).perform(player);

        assertTrue(player.player().emotes().has(Emote.FEAR));
    }

    @Test
    void performAlreadyKnown() {
        assertTrue(player.player().emotes().has(Emote.SIT));

        new LearnEmote(282, Emote.SIT).perform(player);

        requestStack.assertLast(Error.emoteAlreadyKnown());
    }
}
