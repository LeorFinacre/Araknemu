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
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GameGuildMember;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.guild.AcceptGuildInvitation;
import fr.quatrevieux.araknemu.network.game.in.guild.GuildInvitationRequest;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildInvitationAccepted;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildInvitationError;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildJoinedMessage;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildMembers;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildStats;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JoinGuildTest extends GuildHandlerTestCase {
    private GameGuild guild;
    private ExplorationPlayer other;
    private GameSession otherSession;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        guild = createGuild();
        other = makeOtherExplorationPlayer();

        Field field = fr.quatrevieux.araknemu.game.player.GamePlayer.class.getDeclaredField("session");
        field.setAccessible(true);
        otherSession = (GameSession) field.get(other.player());

        handlePacket(new GuildInvitationRequest("Other"));
        requestStack.clear();
        stackOf(other.player()).clear();
    }

    @Test
    void success() throws Exception {
        new JoinGuild().handle(otherSession, new AcceptGuildInvitation(player.id()));

        GameGuildMember member = other.player().guildMember();

        assertSame(guild, member.guild());
        assertEquals(GameGuildMember.RANK_NEW, member.rank());
        assertFalse(player.interactions().interacting());
        assertFalse(other.interactions().interacting());

        requestStack.assertAll(
            new GuildInvitationAccepted("Other"),
            new GuildMembers(member)
        );

        stackOf(other.player()).assertContains(GuildStats.class);
        stackOf(other.player()).assertContains(GuildJoinedMessage.class);
        stackOf(other.player()).assertLast(new GuildMembers(member));
    }

    @Test
    void badInviterId() throws Exception {
        new JoinGuild().handle(otherSession, new AcceptGuildInvitation(404));

        assertNull(other.player().guildMember());
        assertTrue(other.interactions().interacting());
    }

    @Test
    void inviterHasLeftTheGuild() throws Exception {
        guild.leave(guild.member(player.id()));
        requestStack.clear();

        new JoinGuild().handle(otherSession, new AcceptGuildInvitation(player.id()));

        assertNull(other.player().guildMember());
        requestStack.assertLast(GuildInvitationError.cancelled());
        stackOf(other.player()).assertLast(GuildInvitationError.cancelled());
    }
}
