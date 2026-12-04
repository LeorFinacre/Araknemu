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
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GuildService;
import fr.quatrevieux.araknemu.game.handler.event.Disconnected;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DetachGuildMemberTest extends GameBaseCase {
    private GuildService service;
    private GamePlayer player;
    private DetachGuildMember listener;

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
        listener = new DetachGuildMember(service, player);
    }

    @Test
    void event() {
        assertEquals(Disconnected.class, listener.event());
    }

    @Test
    void onDisconnectWithoutGuild() {
        listener.on(new Disconnected());
    }

    @Test
    void onDisconnect() {
        GameGuild guild = service.create(player, "My Guild", new GuildEmblem(1, 2, 3, 4));

        assertTrue(guild.member(player.id()).isOnline());

        listener.on(new Disconnected());

        assertFalse(guild.member(player.id()).isOnline());
    }
}
