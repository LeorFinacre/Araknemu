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

package fr.quatrevieux.araknemu.game.handler.emote;

import fr.quatrevieux.araknemu.data.constant.Emote;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.network.game.in.emote.SetEmoteRequest;
import fr.quatrevieux.araknemu.network.game.out.emote.CannotUseEmote;
import fr.quatrevieux.araknemu.network.game.out.emote.EmoteUsed;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class PlayEmoteTest extends GameBaseCase {
    private PlayEmote handler;
    private ExplorationPlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        handler = new PlayEmote();
        player = explorationPlayer();
        requestStack.clear();
    }

    @Test
    void handleStaticEmote() throws Exception {
        handler.handle(session, new SetEmoteRequest(1));

        assertSame(Emote.SIT, player.emote());
        requestStack.assertLast(new EmoteUsed(player, Emote.SIT, true));
    }

    @Test
    void handleStaticEmoteTwiceShouldStopIt() throws Exception {
        handler.handle(session, new SetEmoteRequest(1));
        handler.handle(session, new SetEmoteRequest(1));

        assertNull(player.emote());
        requestStack.assertLast(new EmoteUsed(player, Emote.SIT, false));
    }

    @Test
    void handleNotStaticEmote() throws Exception {
        player.player().emotes().learn(Emote.BYE);
        requestStack.clear();

        handler.handle(session, new SetEmoteRequest(2));

        assertNull(player.emote());
        requestStack.assertLast(new EmoteUsed(player, Emote.BYE, true));
    }

    @Test
    void handleNotKnownEmote() throws Exception {
        handler.handle(session, new SetEmoteRequest(2));

        assertNull(player.emote());
        requestStack.assertLast(new CannotUseEmote());
    }

    @Test
    void handleUndefinedEmote() throws Exception {
        handler.handle(session, new SetEmoteRequest(404));

        assertNull(player.emote());
        requestStack.assertLast(new CannotUseEmote());
    }
}
