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

import fr.quatrevieux.araknemu.core.network.exception.CloseImmediately;
import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import fr.quatrevieux.araknemu.game.exploration.interaction.guild.GuildCreationDialog;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.network.game.in.guild.CreateGuildRequest;
import fr.quatrevieux.araknemu.network.game.out.game.AddSprites;
import fr.quatrevieux.araknemu.network.game.out.guild.CloseGuildCreation;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildCreated;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildCreationError;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildStats;
import fr.quatrevieux.araknemu.network.game.out.guild.OpenGuildCreation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CreateGuildTest extends GuildHandlerTestCase {
    @Test
    void success() throws Exception {
        player.interactions().start(new GuildCreationDialog(player, service));
        requestStack.assertLast(new OpenGuildCreation());
        requestStack.clear();

        handlePacket(new CreateGuildRequest(new GuildEmblem(1, 2, 3, 4), "My Guild"));

        GameGuild guild = service.byPlayer(player.player());

        assertEquals("My Guild", guild.name());
        assertFalse(player.interactions().interacting());

        requestStack.assertAll(
            new GuildStats(guild.member(player.id())),
            new AddSprites(java.util.Collections.singleton(player.sprite())),
            new GuildCreated(),
            new CloseGuildCreation()
        );
    }

    @Test
    void error() throws Exception {
        player.interactions().start(new GuildCreationDialog(player, service));

        handlePacket(new CreateGuildRequest(new GuildEmblem(1, 2, 3, 4), "ab"));

        requestStack.assertLast(GuildCreationError.nameAlreadyUsed());
        assertNull(service.byPlayer(player.player()));
        assertTrue(player.interactions().interacting());
    }

    @Test
    void emblemAlreadyUsed() throws Exception {
        service.create(makeSimpleGamePlayer(5), "Other", new GuildEmblem(1, 2, 3, 4));
        player.interactions().start(new GuildCreationDialog(player, service));

        handlePacket(new CreateGuildRequest(new GuildEmblem(1, 2, 3, 4), "My Guild"));

        requestStack.assertLast(GuildCreationError.emblemAlreadyUsed());
    }

    @Test
    void alreadyInGuild() throws Exception {
        createGuild();
        player.interactions().start(new GuildCreationDialog(player, service));

        handlePacket(new CreateGuildRequest(new GuildEmblem(4, 3, 2, 1), "Other"));

        requestStack.assertLast(GuildCreationError.alreadyInGuild());
    }

    @Test
    void withoutDialog() {
        assertThrows(IllegalArgumentException.class, () -> handlePacket(new CreateGuildRequest(new GuildEmblem(1, 2, 3, 4), "My Guild")));
        assertNull(service.byPlayer(player.player()));
    }

    @Test
    void notExploring() {
        session.setExploration(null);

        assertThrows(CloseImmediately.class, () -> handlePacket(new CreateGuildRequest(new GuildEmblem(1, 2, 3, 4), "My Guild")));
    }
}
