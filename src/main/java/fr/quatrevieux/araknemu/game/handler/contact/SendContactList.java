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

import fr.quatrevieux.araknemu.data.constant.ContactType;
import fr.quatrevieux.araknemu.game.account.contact.OnlineContacts;
import fr.quatrevieux.araknemu.game.handler.AbstractPlayingPacketHandler;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.spouse.MarriageService;
import fr.quatrevieux.araknemu.game.player.spouse.SpouseJoinService;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.contact.AskContactList;
import fr.quatrevieux.araknemu.network.game.out.contact.ContactsList;
import fr.quatrevieux.araknemu.network.game.out.contact.SpouseInformation;

/**
 * Send the friend or enemy list, with the online state of each contact
 */
public final class SendContactList extends AbstractPlayingPacketHandler<AskContactList> {
    private final OnlineContacts onlineContacts;
    private final MarriageService marriageService;
    private final SpouseJoinService joinService;

    public SendContactList(OnlineContacts onlineContacts, MarriageService marriageService, SpouseJoinService joinService) {
        this.onlineContacts = onlineContacts;
        this.marriageService = marriageService;
        this.joinService = joinService;
    }

    @Override
    protected void handle(GameSession session, GamePlayer player, AskContactList packet) {
        session.send(new ContactsList(packet.type(), onlineContacts.list(player, packet.type())));

        if (packet.type() == ContactType.FRIEND) {
            sendSpouse(session, player);
        }
    }

    private void sendSpouse(GameSession session, GamePlayer player) {
        final GamePlayer onlineSpouse = marriageService.onlineSpouse(player).orElse(null);

        if (onlineSpouse != null) {
            session.send(SpouseInformation.online(onlineSpouse, joinService.follows(player)));
            return;
        }

        marriageService.spouse(player).ifPresent(spouse -> session.send(SpouseInformation.offline(spouse)));
    }

    @Override
    public Class<AskContactList> packet() {
        return AskContactList.class;
    }
}
