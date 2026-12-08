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

import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GameGuildMember;
import fr.quatrevieux.araknemu.game.guild.GuildException;
import fr.quatrevieux.araknemu.game.handler.AbstractPlayingPacketHandler;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.guild.KickGuildMemberRequest;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildKickError;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildMemberKicked;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildMembersRemoved;

/**
 * Kick a member from the guild, or leave the guild
 */
public final class KickGuildMember extends AbstractPlayingPacketHandler<KickGuildMemberRequest> {
    @Override
    public void handle(GameSession session, GamePlayer player, KickGuildMemberRequest packet) {
        final GameGuildMember member = player.guildMember();

        if (member == null) {
            player.send(GuildKickError.notAMember());
            return;
        }

        final GameGuild guild = member.guild();
        final GameGuildMember target = guild.member(packet.name());

        if (target == null) {
            player.send(GuildKickError.notAMember());
            return;
        }

        try {
            guild.kick(member, target);
        } catch (GuildException e) {
            player.send(
                e.reason() == GuildException.Reason.NOT_A_MEMBER
                    ? GuildKickError.notAMember()
                    : GuildKickError.notEnoughRights()
            );
            return;
        }

        // The kicked player is informed by the GuildLeft listener
        if (target != member) {
            player.send(new GuildMemberKicked(member.name(), target.name()));
        }

        guild.send(new GuildMembersRemoved(target.id()));
    }

    @Override
    public Class<KickGuildMemberRequest> packet() {
        return KickGuildMemberRequest.class;
    }
}
