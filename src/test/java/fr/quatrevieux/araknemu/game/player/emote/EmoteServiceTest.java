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

package fr.quatrevieux.araknemu.game.player.emote;

import fr.quatrevieux.araknemu.data.constant.Emote;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.account.event.CharacterCreationStarted;
import fr.quatrevieux.araknemu.game.listener.player.emote.AddDefaultEmote;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.event.GameJoined;
import fr.quatrevieux.araknemu.game.player.event.PlayerLoaded;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class EmoteServiceTest extends GameBaseCase {
    @Test
    void listeners() {
        EmoteService service = new EmoteService();

        assertEquals(PlayerLoaded.class, service.listeners()[0].event());
        assertInstanceOf(AddDefaultEmote.class, service.listeners()[1]);
        assertEquals(CharacterCreationStarted.class, service.listeners()[1].event());
    }

    @Test
    void playerLoadedShouldRegisterListeners() throws Exception {
        GamePlayer player = gamePlayer();
        EmoteService service = new EmoteService();

        service.listeners()[0].on(new PlayerLoaded(player));
        requestStack.clear();

        player.dispatch(new GameJoined());
        requestStack.assertLast("eL262145|0");

        player.emotes().learn(Emote.KROS);
        requestStack.assertLast("eA24|1");
    }
}
