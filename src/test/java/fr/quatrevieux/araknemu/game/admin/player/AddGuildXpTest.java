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
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GuildService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AddGuildXpTest extends CommandTestCase {
    private GamePlayer player;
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
        player = gamePlayer(true);
        command = new AddGuildXp(player, service);
    }

    @Test
    void withoutGuild() throws Exception {
        execute("guildxp", "1000");

        assertOutput("The player Bob has no guild");
    }

    @Test
    void execute() throws Exception {
        GameGuild guild = service.create(player, "My Guild", new GuildEmblem(1, 2, 3, 4));

        execute("guildxp", "15000");

        assertOutput("Add 15000 xp to the guild My Guild (level = 4, boost points = 15)");
        assertEquals(15000, guild.experience());
    }

    @Test
    void executeWithLevel() throws Exception {
        GameGuild guild = service.create(player, "My Guild", new GuildEmblem(1, 2, 3, 4));

        execute("guildxp", "--level", "10");

        assertOutput("Add 192000 xp to the guild My Guild (level = 10, boost points = 45)");
        assertEquals(10, guild.level());
    }

    @Test
    void executeWithLevelTooLow() throws Exception {
        GameGuild guild = service.create(player, "My Guild", new GuildEmblem(1, 2, 3, 4));
        guild.addExperience(15000);

        execute("guildxp", "-l", "3");

        assertOutput("The guild level (4) is already higher than the target level (3)");
    }

    @Test
    void executeAboveMaxLevel() throws Exception {
        GameGuild guild = service.create(player, "My Guild", new GuildEmblem(1, 2, 3, 4));

        execute("guildxp", "--level", "250");

        assertEquals(200, guild.level());
        assertEquals(74072320000L, guild.experience());
    }

    @Test
    void help() {
        assertHelp(
            "guildxp - Add experience to the guild of the player",
            "========================================",
            "SYNOPSIS",
                "\tguildxp [QUANTITY] [--level (-l) N]",
            "OPTIONS",
                "\tQUANTITY : The experience quantity to add. Must be an unsigned number.",
                "\t--level (-l) : The target level. If set, the quantity will be calculated to reach this level. Must be a positive number.",
            "EXAMPLES",
                "\t@John guildxp 1000000    - Add 1 million xp to the guild of John",
                "\t@John guildxp --level 50 - Add xp to the guild of John to reach level 50",
            "PERMISSIONS",
                "\t[ACCESS, MANAGE_PLAYER]"
        );
    }
}
