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

import fr.quatrevieux.araknemu.common.account.Permission;
import fr.quatrevieux.araknemu.game.admin.AbstractCommand;
import fr.quatrevieux.araknemu.game.admin.AdminPerformer;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GameGuildMember;
import fr.quatrevieux.araknemu.game.guild.GuildService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import org.checkerframework.checker.index.qual.NonNegative;
import org.kohsuke.args4j.Argument;
import org.kohsuke.args4j.Option;

/**
 * Add experience to the guild of the player
 */
public final class AddGuildXp extends AbstractCommand<AddGuildXp.Arguments> {
    private final GamePlayer player;
    private final GuildService service;

    public AddGuildXp(GamePlayer player, GuildService service) {
        this.player = player;
        this.service = service;
    }

    @Override
    protected void build(Builder builder) {
        builder
            .help(
                formatter -> formatter
                    .description("Add experience to the guild of the player")
                    .example("@John guildxp 1000000", "Add 1 million xp to the guild of John")
                    .example("@John guildxp --level 50", "Add xp to the guild of John to reach level 50")
            )
            .requires(Permission.MANAGE_PLAYER)
            .arguments(Arguments::new)
        ;
    }

    @Override
    public String name() {
        return "guildxp";
    }

    @Override
    public void execute(AdminPerformer performer, Arguments arguments) {
        final GameGuildMember member = player.guildMember();

        if (member == null) {
            performer.error("The player {} has no guild", player.name());
            return;
        }

        final GameGuild guild = member.guild();
        long quantity = arguments.quantity;

        if (arguments.level > 0) {
            if (arguments.level <= guild.level()) {
                performer.error("The guild level ({}) is already higher than the target level ({})", guild.level(), arguments.level);
                return;
            }

            quantity = Math.max(service.experienceForLevel(Math.min(arguments.level, GameGuild.MAX_LEVEL)) - guild.experience(), 0);
        }

        guild.addExperience(quantity);

        performer.success("Add {} xp to the guild {} (level = {}, boost points = {})", quantity, guild.name(), guild.level(), guild.boostPoints());
    }

    public static final class Arguments {
        @Argument(
            required = false,
            metaVar = "QUANTITY",
            usage = "The experience quantity to add. Must be an unsigned number."
        )
        private @NonNegative long quantity = 0;

        @Option(
            name = "--level",
            aliases = {"-l"},
            usage = "The target level. If set, the quantity will be calculated to reach this level. Must be a positive number."
        )
        private @NonNegative int level = 0;
    }
}
