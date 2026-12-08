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

import fr.arakne.utils.value.constant.Race;
import fr.quatrevieux.araknemu.core.network.exception.CloseImmediately;
import fr.quatrevieux.araknemu.data.constant.ContactType;
import fr.quatrevieux.araknemu.data.living.entity.player.Player;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.account.contact.OnlineContacts;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.spouse.MarriageService;
import fr.quatrevieux.araknemu.game.player.spouse.SpouseJoinService;
import fr.quatrevieux.araknemu.network.game.in.contact.AskContactList;
import fr.quatrevieux.araknemu.network.game.out.contact.ContactsList;
import fr.quatrevieux.araknemu.network.game.out.contact.SpouseInformation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class SendContactListTest extends GameBaseCase {
    private SendContactList handler;
    private GamePlayer player;
    private GamePlayer other;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        handler = new SendContactList(container.get(OnlineContacts.class), container.get(MarriageService.class), container.get(SpouseJoinService.class));
        player = gamePlayer(true);
        other = makeSimpleGamePlayer(10, server.createSession(), true);
        requestStack.clear();
    }

    @Test
    void notPlaying() {
        session.setPlayer(null);

        assertThrows(CloseImmediately.class, () -> handler.handle(session, new AskContactList(ContactType.FRIEND)));
    }

    @Test
    void empty() throws Exception {
        handler.handle(session, new AskContactList(ContactType.FRIEND));
        requestStack.assertLast("FL");

        handler.handle(session, new AskContactList(ContactType.ENEMY));
        requestStack.assertLast("iL");
    }

    @Test
    void friendsWithOnlineAndOfflineContacts() throws Exception {
        player.contacts().add(ContactType.FRIEND, 999, "offline");
        player.contacts().add(ContactType.FRIEND, other.account().id(), "ACCOUNT_10");
        player.contacts().add(ContactType.ENEMY, 998, "enemy");

        handler.handle(session, new AskContactList(ContactType.FRIEND));
        requestStack.assertLast("FL|offline|ACCOUNT_10;?;PLAYER_10;?;-1;" + Race.CRA.ordinal() + ";0;" + (Race.CRA.ordinal() * 10));

        other.contacts().add(ContactType.FRIEND, player.account().id(), "bob");

        handler.handle(session, new AskContactList(ContactType.FRIEND));
        requestStack.assertLast("FL|offline|ACCOUNT_10;1;PLAYER_10;1;0;" + Race.CRA.ordinal() + ";0;" + (Race.CRA.ordinal() * 10));
    }

    @Test
    void enemies() throws Exception {
        player.contacts().add(ContactType.FRIEND, 999, "offline");
        player.contacts().add(ContactType.ENEMY, other.account().id(), "ACCOUNT_10");

        handler.handle(session, new AskContactList(ContactType.ENEMY));
        requestStack.assertLast("iL|ACCOUNT_10;?;PLAYER_10;?;-1;" + Race.CRA.ordinal() + ";0;" + (Race.CRA.ordinal() * 10));
    }

    @Test
    void functional() throws Exception {
        player.contacts().add(ContactType.FRIEND, 999, "offline");

        handlePacket(new AskContactList(ContactType.FRIEND));
        requestStack.assertLast("FL|offline");
    }

    @Test
    void friendsListWithSpouse() throws Exception {
        player.properties().spouse().marry(other.id());

        handler.handle(session, new AskContactList(ContactType.FRIEND));

        requestStack.assertLast(SpouseInformation.online(other, false));
    }

    @Test
    void friendsListWithFollowedSpouse() throws Exception {
        dataSet.pushMaps().pushSubAreas().pushAreas();
        player.properties().spouse().marry(other.id());
        container.get(SpouseJoinService.class).follow(player);

        handler.handle(session, new AskContactList(ContactType.FRIEND));

        requestStack.assertLast(SpouseInformation.online(other, true));
    }

    @Test
    void friendsListWithOfflineSpouse() throws Exception {
        Player offline = dataSet.pushPlayer(dataSet.createPlayer(30));
        player.properties().spouse().marry(30);

        handler.handle(session, new AskContactList(ContactType.FRIEND));

        requestStack.assertLast(SpouseInformation.offline(offline));
    }

    @Test
    void enemiesListShouldNotSendTheSpouse() throws Exception {
        player.properties().spouse().marry(other.id());

        handler.handle(session, new AskContactList(ContactType.ENEMY));

        requestStack.assertLast(new ContactsList(ContactType.ENEMY, java.util.Collections.emptyList()));
    }
}
