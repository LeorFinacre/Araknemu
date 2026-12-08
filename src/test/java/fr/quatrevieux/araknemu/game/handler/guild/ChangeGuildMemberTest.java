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

import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GameGuildMember;
import fr.quatrevieux.araknemu.game.guild.GuildRight;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.network.game.in.guild.ChangeGuildMemberRequest;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildMembers;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildStats;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ChangeGuildMemberTest extends GuildHandlerTestCase {
    @Test
    void changeOtherMember() throws Exception {
        GameGuild guild = createGuild();
        GamePlayer other = makeOtherPlayer();
        GameGuildMember member = guild.join(other);
        GameGuildMember boss = guild.member(player.id());
        requestStack.clear();
        stackOf(other).clear();

        handlePacket(new ChangeGuildMemberRequest(member.id(), 3, 10, GuildRight.INVITE.value()));

        assertEquals(3, member.rank());
        assertEquals(10, member.experiencePercent());
        assertEquals(GuildRight.INVITE.value(), member.rights());

        requestStack.assertAll(
            new GuildStats(boss),
            new GuildMembers(Arrays.asList(boss, member))
        );
        stackOf(other).assertAll(
            new GuildStats(member),
            new GuildMembers(Arrays.asList(boss, member))
        );
    }

    @Test
    void changeSelf() throws Exception {
        GameGuild guild = createGuild();
        GameGuildMember boss = guild.member(player.id());

        handlePacket(new ChangeGuildMemberRequest(player.id(), 3, 10, 0));

        assertEquals(GameGuildMember.RANK_BOSS, boss.rank());
        assertEquals(10, boss.experiencePercent());
        requestStack.assertAll(
            new GuildStats(boss),
            new GuildMembers(boss)
        );
    }

    @Test
    void invalidValueShouldRefreshClient() throws Exception {
        GameGuild guild = createGuild();
        GameGuildMember boss = guild.member(player.id());

        handlePacket(new ChangeGuildMemberRequest(player.id(), 3, 120, 0));

        assertEquals(0, boss.experiencePercent());
        requestStack.assertAll(
            new GuildStats(boss),
            new GuildMembers(boss)
        );
    }

    @Test
    void unknownMember() throws Exception {
        createGuild();

        handlePacket(new ChangeGuildMemberRequest(404, 3, 10, 0));

        requestStack.assertEmpty();
    }

    @Test
    void withoutGuild() throws Exception {
        handlePacket(new ChangeGuildMemberRequest(player.id(), 3, 10, 0));

        requestStack.assertEmpty();
    }
}
