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
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.guild.GuildCreationDialog;
import fr.quatrevieux.araknemu.game.guild.GuildService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;

/**
 * Open the guild creation dialog for the player
 */
public final class OpenGuildCreationDialog extends AbstractCommand<Void> {
    private final GamePlayer player;
    private final GuildService service;

    public OpenGuildCreationDialog(GamePlayer player, GuildService service) {
        this.player = player;
        this.service = service;
    }

    @Override
    protected void build(Builder builder) {
        builder
            .help(
                formatter -> formatter
                    .description("Open the guild creation dialog")
                    .example("@John guildcreate", "Open the guild creation dialog for John")
            )
            .requires(Permission.MANAGE_PLAYER)
        ;
    }

    @Override
    public String name() {
        return "guildcreate";
    }

    @Override
    public void execute(AdminPerformer performer, Void arguments) {
        if (player.guildMember() != null) {
            performer.error("The player {} is already in a guild", player.name());
            return;
        }

        if (!player.isExploring()) {
            performer.error("The player {} must be exploring", player.name());
            return;
        }

        final ExplorationPlayer exploration = player.exploration();

        if (exploration.interactions().busy()) {
            performer.error("The player {} is busy", player.name());
            return;
        }

        exploration.interactions().start(new GuildCreationDialog(exploration, service));
        performer.success("Guild creation dialog opened for {}", player.name());
    }
}
