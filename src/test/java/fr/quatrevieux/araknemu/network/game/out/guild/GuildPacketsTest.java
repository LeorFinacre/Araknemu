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

package fr.quatrevieux.araknemu.network.game.out.guild;

import fr.quatrevieux.araknemu.data.living.entity.guild.Guild;
import fr.quatrevieux.araknemu.data.living.entity.guild.GuildMember;
import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GameGuildMember;
import fr.quatrevieux.araknemu.game.guild.GuildBoost;
import fr.quatrevieux.araknemu.game.guild.GuildRight;
import fr.quatrevieux.araknemu.game.guild.GuildService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GuildPacketsTest extends GameBaseCase {
    private GuildService service;
    private GamePlayer player;
    private GameGuild guild;
    private GameGuildMember boss;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet
            .use(Guild.class)
            .use(GuildMember.class)
        ;

        service = container.get(GuildService.class);
        player = gamePlayer();
        guild = service.create(player, "My Guild", new GuildEmblem(9, 16777215, 44, 0));
        boss = guild.member(player.id());
    }

    @Test
    void guildStats() {
        assertEquals("gSMy Guild|9|9zldr|18|0|1", new GuildStats(boss).toString());
    }

    @Test
    void generalInformation() {
        assertEquals("gIG0|1|0|0|1100", new GuildGeneralInformation(guild).toString());

        guild.addExperience(15000);
        assertEquals("gIG0|4|15000|15000|28000", new GuildGeneralInformation(guild).toString());

        guild.addExperience(100_000_000_000L);
        assertEquals("gIG0|200|74072320000|100000015000|-1", new GuildGeneralInformation(guild).toString());
    }

    @Test
    void members() throws Exception {
        GameGuildMember other = guild.join(makeSimpleGamePlayer(5));
        guild.changeMember(boss, other, 3, 10, GuildRight.INVITE.value());
        guild.leave(other);

        assertEquals(
            "gIM+" + player.id() + ";Bob;50;10;1;0;0;1;1;0;0",
            new GuildMembers(boss).toString()
        );

        assertEquals(
            "gIM+" + player.id() + ";Bob;50;10;1;0;0;1;1;0;0|5;PLAYER_5;1;90;3;0;10;8;0;0;0",
            new GuildMembers(Arrays.asList(boss, other)).toString()
        );
    }

    @Test
    void boosts() {
        guild.addExperience(15000);
        guild.boost(boss, GuildBoost.PODS);
        guild.boostSpell(boss, 462);

        assertEquals(
            "gIB1|0|400|4|1020|100|100|1|9|1040|451;0|452;0|453;0|454;0|455;0|456;0|457;0|458;0|459;0|460;0|461;0|462;1",
            new GuildBoosts(guild, 0).toString()
        );
    }
}
