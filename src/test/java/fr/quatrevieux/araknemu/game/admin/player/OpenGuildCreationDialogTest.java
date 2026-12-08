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

package fr.quatrevieux.araknemu.game.admin.player;

import fr.quatrevieux.araknemu.data.living.entity.guild.Guild;
import fr.quatrevieux.araknemu.data.living.entity.guild.GuildMember;
import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import fr.quatrevieux.araknemu.game.admin.CommandTestCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.guild.GuildCreationDialog;
import fr.quatrevieux.araknemu.game.guild.GuildService;
import fr.quatrevieux.araknemu.network.game.out.guild.OpenGuildCreation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class OpenGuildCreationDialogTest extends CommandTestCase {
    private ExplorationPlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet
            .use(Guild.class)
            .use(GuildMember.class)
        ;

        player = explorationPlayer();
        command = new OpenGuildCreationDialog(player.player(), container.get(GuildService.class));
        requestStack.clear();
    }

    @Test
    void execute() throws Exception {
        execute("guildcreate");

        assertOutput("Guild creation dialog opened for Bob");
        assertNotNull(player.interactions().get(GuildCreationDialog.class));
        requestStack.assertLast(new OpenGuildCreation());
    }

    @Test
    void alreadyInGuild() throws Exception {
        container.get(GuildService.class).create(player.player(), "My Guild", new GuildEmblem(1, 2, 3, 4));

        execute("guildcreate");

        assertOutput("The player Bob is already in a guild");
        assertFalse(player.interactions().interacting());
    }

    @Test
    void busy() throws Exception {
        player.interactions().start(new GuildCreationDialog(player, container.get(GuildService.class)));

        execute("guildcreate");

        assertOutput("The player Bob is busy");
    }

    @Test
    void notExploring() throws Exception {
        command = new OpenGuildCreationDialog(makeSimpleGamePlayer(5), container.get(GuildService.class));

        execute("guildcreate");

        assertOutput("The player PLAYER_5 must be exploring");
    }

    @Test
    void help() {
        assertHelp(
            "guildcreate - Open the guild creation dialog",
            "========================================",
            "SYNOPSIS",
                "\tguildcreate",
            "EXAMPLES",
                "\t@John guildcreate - Open the guild creation dialog for John",
            "PERMISSIONS",
                "\t[ACCESS, MANAGE_PLAYER]"
        );
    }
}
