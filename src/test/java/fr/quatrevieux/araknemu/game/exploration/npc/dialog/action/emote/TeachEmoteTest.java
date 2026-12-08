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

package fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.emote;

import fr.quatrevieux.araknemu.data.constant.Emote;
import fr.quatrevieux.araknemu.data.world.entity.environment.npc.ResponseAction;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TeachEmoteTest extends GameBaseCase {
    private ExplorationPlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        player = explorationPlayer();
        requestStack.clear();
    }

    @Test
    void factory() {
        TeachEmote.Factory factory = new TeachEmote.Factory();

        assertEquals("TEACH_EMOTE", factory.type());
        assertEquals(Emote.REST, ((TeachEmote) factory.create(new ResponseAction(4598, "TEACH_EMOTE", "19"))).emote());
        assertThrows(IllegalArgumentException.class, () -> factory.create(new ResponseAction(4598, "TEACH_EMOTE", "404")));
    }

    @Test
    void teach() {
        TeachEmote action = new TeachEmote(Emote.POINT);

        assertTrue(action.check(player));
        assertFalse(player.player().emotes().has(Emote.POINT));

        action.apply(player);

        assertTrue(player.player().emotes().has(Emote.POINT));
        requestStack.assertNotContainsPrefix("Im");
        assertTrue(requestStack.channel.getMessages().size() > 0);
    }

    @Test
    void alreadyKnownDoesNothing() {
        player.player().emotes().learn(Emote.POINT);
        requestStack.clear();

        TeachEmote action = new TeachEmote(Emote.POINT);

        assertTrue(action.check(player));
        action.apply(player);

        assertTrue(player.player().emotes().has(Emote.POINT));
        requestStack.assertEmpty();
    }
}
