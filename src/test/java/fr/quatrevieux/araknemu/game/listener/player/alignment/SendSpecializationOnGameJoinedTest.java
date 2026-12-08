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

package fr.quatrevieux.araknemu.game.listener.player.alignment;

import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.event.GameJoined;
import fr.quatrevieux.araknemu.network.game.out.alignment.SetSpecialization;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SendSpecializationOnGameJoinedTest extends GameBaseCase {
    private GamePlayer player;
    private SendSpecializationOnGameJoined listener;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        player = gamePlayer(true);
        listener = new SendSpecializationOnGameJoined(player);
        requestStack.clear();
    }

    @Test
    void notAligned() {
        listener.on(new GameJoined());

        requestStack.assertEmpty();
    }

    @Test
    void aligned() {
        player.properties().alignment().change(Alignment.BRAKMARIAN);
        requestStack.clear();

        listener.on(new GameJoined());

        requestStack.assertLast(new SetSpecialization(18));
    }
}
