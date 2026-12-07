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

package fr.quatrevieux.araknemu.game.chat.channel;

import fr.quatrevieux.araknemu.game.chat.ChannelType;
import fr.quatrevieux.araknemu.game.chat.event.BroadcastedMessage;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GuildService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.PlayerService;
import fr.quatrevieux.araknemu.network.game.in.chat.Message;

/**
 * Channel of the guild : the message is sent to all the online members of the sender's guild
 */
public final class GuildChannel implements Channel {
    private final GuildService guildService;
    private final PlayerService playerService;

    public GuildChannel(GuildService guildService, PlayerService playerService) {
        this.guildService = guildService;
        this.playerService = playerService;
    }

    @Override
    public ChannelType type() {
        return ChannelType.GUILD;
    }

    @Override
    public boolean authorized(GamePlayer from) {
        return guildService.byPlayer(from) != null;
    }

    @Override
    public void send(GamePlayer from, Message message) {
        final GameGuild guild = guildService.byPlayer(from);

        if (guild == null) {
            return;
        }

        final BroadcastedMessage event = new BroadcastedMessage(type(), from, message.message(), message.items());

        playerService
            .filter(player -> guildService.byPlayer(player) == guild)
            .forEach(player -> player.dispatch(event))
        ;
    }
}
