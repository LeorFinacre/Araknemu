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
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.guild.KickGuildMemberRequest;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildKickError;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildMemberKicked;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildMembersRemoved;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class KickGuildMemberTest extends GuildHandlerTestCase {
    private GameSession sessionOf(GamePlayer player) throws Exception {
        Field field = GamePlayer.class.getDeclaredField("session");
        field.setAccessible(true);

        return (GameSession) field.get(player);
    }

    @Test
    void kick() throws Exception {
        GameGuild guild = createGuild();
        ExplorationPlayer other = makeOtherExplorationPlayer();
        GameGuildMember member = guild.join(other.player());
        requestStack.clear();

        handlePacket(new KickGuildMemberRequest("other"));

        assertNull(guild.member(member.id()));
        assertNull(other.player().guildMember());
        requestStack.assertAll(
            new GuildMemberKicked("Bob", "Other"),
            new GuildMembersRemoved(member.id())
        );
        stackOf(other.player()).assertContains(GuildMemberKicked.class);
        stackOf(other.player()).assertOne(new GuildMemberKicked("Bob", "Other"));
    }

    @Test
    void leave() throws Exception {
        GameGuild guild = createGuild();
        ExplorationPlayer other = makeOtherExplorationPlayer();
        GameGuildMember member = guild.join(other.player());
        requestStack.clear();

        new KickGuildMember().handle(sessionOf(other.player()), new KickGuildMemberRequest("Other"));

        assertNull(guild.member(member.id()));
        requestStack.assertLast(new GuildMembersRemoved(member.id()));
        stackOf(other.player()).assertOne(new GuildMemberKicked("Other", "Other"));
    }

    @Test
    void lastMemberLeave() throws Exception {
        GameGuild guild = createGuild();

        handlePacket(new KickGuildMemberRequest("Bob"));

        assertNull(service.get(guild.id()));
        assertNull(player.player().guildMember());
        requestStack.assertOne(new GuildMemberKicked("Bob", "Bob"));
    }

    @Test
    void bossCannotLeave() throws Exception {
        GameGuild guild = createGuild();
        guild.join(makeOtherPlayer());
        requestStack.clear();

        handlePacket(new KickGuildMemberRequest("Bob"));

        requestStack.assertLast(GuildKickError.notEnoughRights());
        assertNotNull(player.player().guildMember());
    }

    @Test
    void notEnoughRights() throws Exception {
        GameGuild guild = createGuild();
        GamePlayer other = makeOtherPlayer();
        guild.join(other);
        guild.join(makeSimpleGamePlayer(5));

        new KickGuildMember().handle(sessionOf(other), new KickGuildMemberRequest("PLAYER_5"));
        stackOf(other).assertLast(GuildKickError.notEnoughRights());

        new KickGuildMember().handle(sessionOf(other), new KickGuildMemberRequest("Bob"));
        stackOf(other).assertLast(GuildKickError.notEnoughRights());

        assertNotNull(guild.member(5));
    }

    @Test
    void notAMember() throws Exception {
        createGuild();

        handlePacket(new KickGuildMemberRequest("NotFound"));

        requestStack.assertLast(GuildKickError.notAMember());
    }

    @Test
    void withoutGuild() throws Exception {
        handlePacket(new KickGuildMemberRequest("Bob"));

        requestStack.assertLast(GuildKickError.notAMember());
    }
}
