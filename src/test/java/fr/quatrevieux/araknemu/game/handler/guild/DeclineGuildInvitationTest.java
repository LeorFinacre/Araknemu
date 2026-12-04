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

package fr.quatrevieux.araknemu.game.handler.guild;

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.guild.GuildInvitationRequest;
import fr.quatrevieux.araknemu.network.game.in.guild.RefuseGuildInvitation;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildInvitationError;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

class DeclineGuildInvitationTest extends GuildHandlerTestCase {
    private ExplorationPlayer other;
    private GameSession otherSession;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        createGuild();
        other = makeOtherExplorationPlayer();

        Field field = fr.quatrevieux.araknemu.game.player.GamePlayer.class.getDeclaredField("session");
        field.setAccessible(true);
        otherSession = (GameSession) field.get(other.player());

        handlePacket(new GuildInvitationRequest("Other"));
        requestStack.clear();
        stackOf(other.player()).clear();
    }

    @Test
    void refusedByTarget() throws Exception {
        new DeclineGuildInvitation().handle(otherSession, new RefuseGuildInvitation(player.id()));

        requestStack.assertLast(GuildInvitationError.refused("Other"));
        stackOf(other.player()).assertLast(GuildInvitationError.cancelled());
        assertFalse(player.interactions().interacting());
        assertFalse(other.interactions().interacting());
        assertNull(other.player().guildMember());
    }

    @Test
    void cancelledByInviter() throws Exception {
        handlePacket(new RefuseGuildInvitation(player.id()));

        requestStack.assertLast(GuildInvitationError.cancelled());
        stackOf(other.player()).assertLast(GuildInvitationError.cancelled());
        assertFalse(player.interactions().interacting());
        assertFalse(other.interactions().interacting());
    }
}
