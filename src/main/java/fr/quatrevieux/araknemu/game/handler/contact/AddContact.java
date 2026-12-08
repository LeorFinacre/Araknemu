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
import fr.quatrevieux.araknemu.game.account.contact.ContactEntry;
import fr.quatrevieux.araknemu.game.account.contact.ContactException;
import fr.quatrevieux.araknemu.game.account.contact.OnlineContacts;
import fr.quatrevieux.araknemu.game.handler.AbstractPlayingPacketHandler;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.contact.AddContactRequest;
import fr.quatrevieux.araknemu.network.game.in.contact.ContactTarget;
import fr.quatrevieux.araknemu.network.game.out.contact.AddContactError;
import fr.quatrevieux.araknemu.network.game.out.contact.AddContactSuccess;

import java.util.Optional;

/**
 * Add a friend or an enemy
 * The target player must be online
 */
public final class AddContact extends AbstractPlayingPacketHandler<AddContactRequest> {
    private final OnlineContacts onlineContacts;

    public AddContact(OnlineContacts onlineContacts) {
        this.onlineContacts = onlineContacts;
    }

    @Override
    protected void handle(GameSession session, GamePlayer player, AddContactRequest packet) {
        final GamePlayer target = find(packet.target())
            .orElseThrow(() -> new ErrorPacket(new AddContactError(packet.type(), ContactException.Reason.NOT_FOUND)))
        ;

        final ContactEntry entry;

        try {
            entry = player.contacts().add(packet.type(), target.account().id(), target.account().pseudo());
        } catch (ContactException e) {
            throw new ErrorPacket(new AddContactError(packet.type(), e.reason()), e);
        }

        session.send(new AddContactSuccess(onlineContacts.status(player, entry)));
    }

    @Override
    public Class<AddContactRequest> packet() {
        return AddContactRequest.class;
    }

    private Optional<GamePlayer> find(ContactTarget target) {
        return target.account()
            ? onlineContacts.byPseudo(target.name())
            : onlineContacts.byName(target.name())
        ;
    }
}
