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
import fr.quatrevieux.araknemu.game.party.Party;
import fr.quatrevieux.araknemu.game.party.PartyService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.network.game.in.chat.Message;

/**
 * Channel of the party : the message is sent to all the members of the sender's party
 */
public final class PartyChannel implements Channel {
    private final PartyService service;

    public PartyChannel(PartyService service) {
        this.service = service;
    }

    @Override
    public ChannelType type() {
        return ChannelType.GROUP;
    }

    @Override
    public boolean authorized(GamePlayer from) {
        return service.inParty(from);
    }

    @Override
    public void send(GamePlayer from, Message message) {
        final Party party = service.get(from);

        if (party != null) {
            party.dispatch(new BroadcastedMessage(type(), from, message.message(), message.items()));
        }
    }
}
