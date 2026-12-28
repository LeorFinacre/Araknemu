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
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.PlayerService;
import fr.quatrevieux.araknemu.game.player.alignment.DishonorSanction;
import fr.quatrevieux.araknemu.game.player.alignment.PlayerAlignment;
import fr.quatrevieux.araknemu.network.game.in.chat.Message;

/**
 * Alignment channel: the message is sent to all the online players of the same alignment
 * Neutral players cannot use this channel, and dishonor points forbid it
 */
public final class AlignmentChannel implements Channel {
    private final PlayerService playerService;

    public AlignmentChannel(PlayerService playerService) {
        this.playerService = playerService;
    }

    @Override
    public ChannelType type() {
        return ChannelType.PVP;
    }

    @Override
    public boolean authorized(GamePlayer from) {
        final PlayerAlignment alignment = from.properties().alignment();

        return alignment.aligned() && !alignment.sanctioned(DishonorSanction.ALIGNMENT_CHANNEL);
    }

    @Override
    public void send(GamePlayer from, Message message) {
        if (!authorized(from)) {
            return;
        }

        final BroadcastedMessage event = new BroadcastedMessage(type(), from, message.message(), message.items());

        playerService
            .filter(player -> authorized(player) && player.properties().alignment().side() == from.properties().alignment().side())
            .forEach(player -> player.dispatch(event))
        ;
    }
}
