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

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.guild.GuildInvitationHandler;
import fr.quatrevieux.araknemu.game.handler.AbstractExploringPacketHandler;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.PlayerService;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.guild.GuildInvitationRequest;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildInvitationError;

/**
 * Invite a player into the guild
 */
public final class InviteInGuild extends AbstractExploringPacketHandler<GuildInvitationRequest> {
    private final PlayerService playerService;
    private final GuildInvitationHandler invitationHandler;

    public InviteInGuild(PlayerService playerService, GuildInvitationHandler invitationHandler) {
        this.playerService = playerService;
        this.invitationHandler = invitationHandler;
    }

    @Override
    public void handle(GameSession session, ExplorationPlayer exploration, GuildInvitationRequest packet) {
        if (exploration.interactions().busy()) {
            exploration.send(GuildInvitationError.busy());
            return;
        }

        if (!playerService.isOnline(packet.name())) {
            exploration.send(GuildInvitationError.unknown());
            return;
        }

        final GamePlayer target = playerService.get(packet.name());

        if (!target.isExploring()) {
            exploration.send(GuildInvitationError.busy());
            return;
        }

        exploration.interactions().start(invitationHandler.invitation(exploration, target.exploration()));
    }

    @Override
    public Class<GuildInvitationRequest> packet() {
        return GuildInvitationRequest.class;
    }
}
