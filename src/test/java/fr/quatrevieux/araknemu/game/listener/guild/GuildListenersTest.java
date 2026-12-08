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

package fr.quatrevieux.araknemu.game.listener.guild;

import fr.quatrevieux.araknemu.data.living.entity.guild.Guild;
import fr.quatrevieux.araknemu.data.living.entity.guild.GuildMember;
import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GameGuildMember;
import fr.quatrevieux.araknemu.game.guild.GuildService;
import fr.quatrevieux.araknemu.game.guild.event.GuildJoined;
import fr.quatrevieux.araknemu.game.guild.event.GuildLeft;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.event.GameJoined;
import fr.quatrevieux.araknemu.network.game.out.game.AddSprites;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildMemberKicked;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildStats;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GuildListenersTest extends GameBaseCase {
    private GuildService service;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet
            .use(Guild.class)
            .use(GuildMember.class)
        ;

        service = container.get(GuildService.class);
    }

    @Test
    void sendGuildStats() throws Exception {
        GamePlayer player = gamePlayer();
        GameGuild guild = service.create(player, "My Guild", new GuildEmblem(1, 2, 3, 4));
        GameGuildMember member = guild.member(player.id());
        SendGuildStats listener = new SendGuildStats(player);
        requestStack.clear();

        listener.on(new GuildJoined(guild, member));

        assertEquals(GuildJoined.class, listener.event());
        requestStack.assertLast(new GuildStats(member));
    }

    @Test
    void sendGuildStatsOnGameJoined() throws Exception {
        GamePlayer player = gamePlayer();
        SendGuildStatsOnGameJoined listener = new SendGuildStatsOnGameJoined(player);

        assertEquals(GameJoined.class, listener.event());

        requestStack.clear();
        listener.on(new GameJoined());
        requestStack.assertEmpty();

        GameGuild guild = service.create(player, "My Guild", new GuildEmblem(1, 2, 3, 4));
        requestStack.clear();

        listener.on(new GameJoined());
        requestStack.assertLast(new GuildStats(guild.member(player.id())));
    }

    @Test
    void sendGuildLeft() throws Exception {
        GamePlayer player = gamePlayer();
        GameGuild guild = service.create(player, "My Guild", new GuildEmblem(1, 2, 3, 4));
        SendGuildLeft listener = new SendGuildLeft(player);
        requestStack.clear();

        listener.on(new GuildLeft(guild, guild.member(player.id()), "Robert"));

        assertEquals(GuildLeft.class, listener.event());
        requestStack.assertLast(new GuildMemberKicked("Robert", "Bob"));
    }

    @Test
    void refreshSpriteOnGuildJoined() throws Exception {
        ExplorationPlayer exploration = explorationPlayer();
        GameGuild guild = service.create(exploration.player(), "My Guild", new GuildEmblem(1, 2, 3, 4));
        RefreshSpriteOnGuildJoined listener = new RefreshSpriteOnGuildJoined(exploration.player());
        requestStack.clear();

        listener.on(new GuildJoined(guild, guild.member(exploration.id())));

        assertEquals(GuildJoined.class, listener.event());
        requestStack.assertLast(new AddSprites(Collections.singleton(exploration.sprite())));
    }

    @Test
    void refreshSpriteOnGuildLeft() throws Exception {
        ExplorationPlayer exploration = explorationPlayer();
        GameGuild guild = service.create(exploration.player(), "My Guild", new GuildEmblem(1, 2, 3, 4));
        RefreshSpriteOnGuildLeft listener = new RefreshSpriteOnGuildLeft(exploration.player());
        requestStack.clear();

        listener.on(new GuildLeft(guild, guild.member(exploration.id()), "Bob"));

        assertEquals(GuildLeft.class, listener.event());
        requestStack.assertLast(new AddSprites(Collections.singleton(exploration.sprite())));
    }

    @Test
    void refreshSpriteNotExploring() throws Exception {
        GamePlayer player = gamePlayer();
        GameGuild guild = service.create(player, "My Guild", new GuildEmblem(1, 2, 3, 4));
        requestStack.clear();

        new RefreshSpriteOnGuildJoined(player).on(new GuildJoined(guild, guild.member(player.id())));
        new RefreshSpriteOnGuildLeft(player).on(new GuildLeft(guild, guild.member(player.id()), "Bob"));

        requestStack.assertEmpty();
    }
}
