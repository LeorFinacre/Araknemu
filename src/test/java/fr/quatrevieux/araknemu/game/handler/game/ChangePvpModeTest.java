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

package fr.quatrevieux.araknemu.game.handler.game;

import fr.quatrevieux.araknemu.core.network.exception.ErrorPacket;
import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.player.alignment.PlayerAlignment;
import fr.quatrevieux.araknemu.network.game.in.game.PvpModeRequest;
import fr.quatrevieux.araknemu.network.game.out.game.AskDisablePvp;
import fr.quatrevieux.araknemu.network.game.out.game.RefreshSprite;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChangePvpModeTest extends GameBaseCase {
    private ChangePvpMode handler;
    private ExplorationPlayer player;
    private PlayerAlignment alignment;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        handler = new ChangePvpMode();
        player = explorationPlayer();
        alignment = player.player().properties().alignment();
        requestStack.clear();
    }

    @Test
    void notAligned() {
        assertThrows(ErrorPacket.class, () -> handler.handle(session, new PvpModeRequest(PvpModeRequest.Action.ENABLE)));
        assertFalse(alignment.pvpEnabled());
    }

    @Test
    void enable() throws Exception {
        alignment.change(Alignment.BONTARIAN);
        requestStack.clear();

        handler.handle(session, new PvpModeRequest(PvpModeRequest.Action.ENABLE));

        assertTrue(alignment.pvpEnabled());
        requestStack.assertLast(new RefreshSprite(player.sprite()));
        assertTrue(player.sprite().toString().contains(";1,0,1,51;"));

        assertThrows(ErrorPacket.class, () -> handler.handle(session, new PvpModeRequest(PvpModeRequest.Action.ENABLE)));
    }

    @Test
    void askDisable() throws Exception {
        alignment.change(Alignment.BONTARIAN);
        alignment.addHonor(2000);
        alignment.enablePvp();
        requestStack.clear();

        handler.handle(session, new PvpModeRequest(PvpModeRequest.Action.ASK_DISABLE));

        requestStack.assertLast(new AskDisablePvp(100));
        assertTrue(alignment.pvpEnabled());
    }

    @Test
    void disable() throws Exception {
        alignment.change(Alignment.BONTARIAN);
        alignment.addHonor(2000);
        alignment.enablePvp();
        requestStack.clear();

        handler.handle(session, new PvpModeRequest(PvpModeRequest.Action.DISABLE));

        assertFalse(alignment.pvpEnabled());
        assertEquals(1900, alignment.honor());
        requestStack.assertLast(new RefreshSprite(player.sprite()));
        assertTrue(player.sprite().toString().contains(";1,0,0,51;"));
    }
}
