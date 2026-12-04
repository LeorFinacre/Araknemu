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
import fr.quatrevieux.araknemu.network.game.in.guild.ChangeGuildMemberRequest;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildMembers;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildStats;

import java.util.Arrays;

/**
 * Change the rank, rights and experience percent of a guild member
 */
public final class ChangeGuildMember extends AbstractPlayingPacketHandler<ChangeGuildMemberRequest> {
    @Override
    public void handle(GameSession session, GamePlayer player, ChangeGuildMemberRequest packet) {
        final GameGuildMember member = player.guildMember();

        if (member == null) {
            return;
        }

        final GameGuild guild = member.guild();
        final GameGuildMember target = guild.member(packet.memberId());

        if (target == null) {
            return;
        }

        try {
            guild.changeMember(member, target, packet.rank(), packet.experiencePercent(), packet.rights());
        } catch (GuildException e) {
            // Invalid values: ignore the request, and refresh the client data
        }

        player.send(new GuildStats(member));

        if (target != member) {
            target.send(new GuildStats(target));
        }

        guild.send(new GuildMembers(target != member ? Arrays.asList(member, target) : Arrays.asList(member)));
    }

    @Override
    public Class<ChangeGuildMemberRequest> packet() {
        return ChangeGuildMemberRequest.class;
    }
}
