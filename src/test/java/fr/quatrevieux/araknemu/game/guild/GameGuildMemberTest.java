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

package fr.quatrevieux.araknemu.game.guild;

import fr.arakne.utils.value.constant.Gender;
import fr.arakne.utils.value.constant.Race;
import fr.quatrevieux.araknemu.data.living.entity.guild.Guild;
import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.living.entity.guild.GuildMember;
import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameGuildMemberTest extends GameBaseCase {
    private GameGuild guild;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        guild = new GameGuild(new Guild(1, 1, "My Guild", new GuildEmblem(1, 2, 3, 4), 1, 0, 0, 1000, 100, 100, 1, new HashMap<>()), container.get(GuildService.class));
    }

    @Test
    void guild() {
        assertSame(guild, new GameGuildMember(guild, new GuildMember(5), "Robert", Race.ENIRIPSA, Gender.FEMALE, 12, Alignment.NEUTRAL).guild());
    }

    @Test
    void offline() {
        GameGuildMember member = new GameGuildMember(guild, new GuildMember(5, 1, 3, GuildRight.INVITE.value(), 10, 150), "Robert", Race.ENIRIPSA, Gender.FEMALE, 12, Alignment.NEUTRAL);

        assertEquals(5, member.id());
        assertEquals("Robert", member.name());
        assertEquals(12, member.level());
        assertEquals(71, member.gfxId());
        assertEquals(3, member.rank());
        assertEquals(GuildRight.INVITE.value(), member.rights());
        assertEquals(10, member.experiencePercent());
        assertEquals(150, member.givenExperience());
        assertFalse(member.isBoss());
        assertTrue(member.can(GuildRight.INVITE));
        assertFalse(member.can(GuildRight.BAN));
        assertFalse(member.isOnline());
        assertNull(member.player());

        member.send("hello");
    }

    @Test
    void bossHasAllRights() {
        GameGuildMember member = new GameGuildMember(guild, new GuildMember(5, 1, 1, GuildRight.BOSS.value(), 0, 0), "Robert", Race.ENIRIPSA, Gender.FEMALE, 12, Alignment.NEUTRAL);

        assertTrue(member.isBoss());

        for (GuildRight right : GuildRight.values()) {
            assertTrue(member.can(right));
        }
    }

    @Test
    void attachAndDetach() throws Exception {
        GamePlayer player = gamePlayer();
        GameGuildMember member = new GameGuildMember(guild, new GuildMember(player.id(), 1, 0, 0, 0, 0), "Bob", Race.FECA, Gender.MALE, 12, Alignment.NEUTRAL);

        member.attach(player);

        assertTrue(member.isOnline());
        assertSame(player, member.player());
        assertSame(member, player.guildMember());
        assertEquals(50, member.level());

        member.send("hello");
        requestStack.assertLast("hello");

        member.detach();

        assertFalse(member.isOnline());
        assertNull(player.guildMember());
        assertEquals(50, member.level());
        assertEquals(0, member.hoursSinceLastConnection());
    }

    @Test
    void hoursSinceLastConnection() throws Exception {
        assertEquals(0, new GameGuildMember(guild, new GuildMember(5), "Robert", Race.ENIRIPSA, Gender.FEMALE, 12, Alignment.NEUTRAL).hoursSinceLastConnection());

        GameGuildMember member = new GameGuildMember(guild, new GuildMember(5), "Robert", Race.ENIRIPSA, Gender.FEMALE, 12, Alignment.NEUTRAL, Instant.now().minus(Duration.ofHours(50)).minusSeconds(60));
        assertEquals(50, member.hoursSinceLastConnection());

        // Online : 0
        member.attach(gamePlayer());
        assertEquals(0, member.hoursSinceLastConnection());
    }

    @Test
    void alignment() throws Exception {
        GamePlayer player = gamePlayer();
        GameGuildMember member = new GameGuildMember(guild, new GuildMember(player.id(), 1, 0, 0, 0, 0), "Bob", Race.FECA, Gender.MALE, 12, Alignment.MERCENARY);

        assertEquals(Alignment.MERCENARY, member.alignment());

        member.attach(player);
        player.properties().alignment().change(Alignment.BONTARIAN);
        assertEquals(Alignment.BONTARIAN, member.alignment());

        member.detach();
        assertEquals(Alignment.BONTARIAN, member.alignment());
    }
}
