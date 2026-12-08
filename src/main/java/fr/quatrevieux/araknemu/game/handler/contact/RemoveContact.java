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

package fr.quatrevieux.araknemu.game.handler.contact;

import fr.quatrevieux.araknemu.core.network.exception.ErrorPacket;
import fr.quatrevieux.araknemu.game.account.contact.ContactException;
import fr.quatrevieux.araknemu.game.account.contact.OnlineContacts;
import fr.quatrevieux.araknemu.game.handler.AbstractPlayingPacketHandler;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.contact.RemoveContactRequest;
import fr.quatrevieux.araknemu.network.game.out.contact.RemoveContactError;
import fr.quatrevieux.araknemu.network.game.out.contact.RemoveContactSuccess;

/**
 * Remove a friend or an enemy
 *
 * The contact can be removed by its account pseudo at any time,
 * or by its character name only if the character is online
 */
public final class RemoveContact extends AbstractPlayingPacketHandler<RemoveContactRequest> {
    private final OnlineContacts onlineContacts;

    public RemoveContact(OnlineContacts onlineContacts) {
        this.onlineContacts = onlineContacts;
    }

    @Override
    protected void handle(GameSession session, GamePlayer player, RemoveContactRequest packet) {
        final String pseudo = packet.target().account()
            ? packet.target().name()
            : onlineContacts.byName(packet.target().name())
                .map(target -> target.account().pseudo())
                .orElseThrow(() -> new ErrorPacket(new RemoveContactError(packet.type())))
        ;

        try {
            player.contacts().remove(packet.type(), pseudo);
        } catch (ContactException e) {
            throw new ErrorPacket(new RemoveContactError(packet.type()), e);
        }

        session.send(new RemoveContactSuccess(packet.type()));
    }

    @Override
    public Class<RemoveContactRequest> packet() {
        return RemoveContactRequest.class;
    }
}
