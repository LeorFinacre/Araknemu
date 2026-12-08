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

package fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.guild;

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.StartInteraction;
import fr.quatrevieux.araknemu.game.exploration.interaction.guild.GuildCreationDialog;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.ClickableCellAction;
import fr.quatrevieux.araknemu.game.guild.GuildService;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildCreationError;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import org.checkerframework.checker.index.qual.NonNegative;

/**
 * Pedestal of the guild temple : open the guild creation dialog when the player has a guildalogemme
 * The guildalogemme is consumed when the guild is created
 */
public final class GuildCreationPedestal implements ClickableCellAction {
    public static final int ACTION_ID = 3;

    private final @NonNegative int cell;
    private final GuildService service;

    public GuildCreationPedestal(@NonNegative int cell, GuildService service) {
        this.cell = cell;
        this.service = service;
    }

    @Override
    public void perform(ExplorationPlayer player) {
        // The move to the pedestal is still the current game action : only check for an opened dialog
        if (player.interactions().interacting()) {
            return;
        }

        if (service.member(player.player()) != null) {
            player.send(GuildCreationError.alreadyInGuild());
            return;
        }

        if (GuildCreationDialog.guildalogemme(player) == null) {
            player.send(new Error(GuildCreationDialog.MISSING_ITEM_ERROR));
            return;
        }

        player.interactions().push(new StartInteraction(player, new GuildCreationDialog(player, service, true)));
    }

    @Override
    public @NonNegative int cell() {
        return cell;
    }
}
