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

package fr.quatrevieux.araknemu.game.account.contact;

import fr.quatrevieux.araknemu.core.event.DefaultListenerAggregate;
import fr.quatrevieux.araknemu.core.event.ListenerAggregate;
import fr.quatrevieux.araknemu.data.constant.ContactType;
import fr.quatrevieux.araknemu.data.living.entity.account.Account;
import fr.quatrevieux.araknemu.data.living.entity.account.AccountContact;
import fr.quatrevieux.araknemu.data.living.entity.account.AccountContactSettings;
import fr.quatrevieux.araknemu.data.living.repository.account.AccountContactRepository;
import fr.quatrevieux.araknemu.data.living.repository.account.AccountContactSettingsRepository;
import fr.quatrevieux.araknemu.data.living.repository.account.AccountRepository;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.account.GameAccount;
import fr.quatrevieux.araknemu.game.listener.player.contact.DeleteContact;
import fr.quatrevieux.araknemu.game.listener.player.contact.SaveContact;
import fr.quatrevieux.araknemu.game.listener.player.contact.SaveContactSettings;
import fr.quatrevieux.araknemu.game.listener.player.contact.SendNotifyOnConnectState;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.event.PlayerLoaded;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ContactServiceTest extends GameBaseCase {
    private ContactService service;
    private AccountContactRepository repository;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet
            .use(Account.class)
            .use(AccountContact.class, AccountContactSettings.class)
        ;

        repository = container.get(AccountContactRepository.class);
        service = new ContactService(
            repository,
            container.get(AccountContactSettingsRepository.class),
            container.get(AccountRepository.class),
            container.get(GameConfiguration.class).player()
        );

        login();

        // Store the logged account (id = 1), so other pushed accounts will not share its id
        assertEquals(session.account().id(), dataSet.push(new Account(-1, "toto", "", "bob")).id());
    }

    @Test
    void playerLoadedListener() throws Exception {
        ListenerAggregate dispatcher = new DefaultListenerAggregate();
        dispatcher.register(service);

        GamePlayer player = gamePlayer();
        dispatcher.dispatch(new PlayerLoaded(player));

        assertTrue(player.dispatcher().has(SaveContact.class));
        assertTrue(player.dispatcher().has(DeleteContact.class));
        assertTrue(player.dispatcher().has(SaveContactSettings.class));
        assertTrue(player.dispatcher().has(SendNotifyOnConnectState.class));
    }

    @Test
    void loadEmpty() {
        ContactList list = service.load(session, session.account());

        assertTrue(list.all(ContactType.FRIEND).isEmpty());
        assertTrue(list.all(ContactType.ENEMY).isEmpty());
    }

    @Test
    void loadWithContacts() {
        GameAccount account = session.account();

        Account alice = dataSet.push(new Account(-1, "alice", "", "Alice"));
        Account robert = dataSet.push(new Account(-1, "robert", "", "Robert"));
        Account other = dataSet.push(new Account(-1, "other", "", "Other"));

        dataSet.push(new AccountContact(account.id(), account.serverId(), alice.id(), ContactType.FRIEND));
        dataSet.push(new AccountContact(account.id(), account.serverId(), robert.id(), ContactType.ENEMY));
        dataSet.push(new AccountContact(account.id(), account.serverId() + 1, other.id(), ContactType.FRIEND)); // Other server
        dataSet.push(new AccountContact(other.id(), account.serverId(), alice.id(), ContactType.FRIEND)); // Other account

        ContactList list = service.load(session, account);

        assertEquals("Alice", list.all(ContactType.FRIEND).stream().map(ContactEntry::pseudo).collect(Collectors.joining(",")));
        assertEquals("Robert", list.all(ContactType.ENEMY).stream().map(ContactEntry::pseudo).collect(Collectors.joining(",")));
        assertEquals(alice.id(), list.find(ContactType.FRIEND, "alice").get().accountId());
        assertFalse(list.get(other.id()).isPresent());
    }

    @Test
    void loadShouldIgnoreDeletedAccounts() {
        GameAccount account = session.account();

        Account alice = dataSet.push(new Account(-1, "alice", "", "Alice"));

        dataSet.push(new AccountContact(account.id(), account.serverId(), alice.id(), ContactType.FRIEND));
        dataSet.push(new AccountContact(account.id(), account.serverId(), 9999, ContactType.FRIEND));

        ContactList list = service.load(session, account);

        assertEquals(1, list.count(ContactType.FRIEND));
        assertTrue(list.has(ContactType.FRIEND, alice.id()));
        assertFalse(list.get(9999).isPresent());
    }

    @Test
    void loadShouldUseConfiguredMaxSize() throws ContactException {
        setConfigValue("player.contacts.max", "1");

        ContactList list = service.load(session, session.account());
        list.add(ContactType.FRIEND, 10, "Alice");

        assertTrue(list.isFull(ContactType.FRIEND));

        ContactException e = assertThrows(ContactException.class, () -> list.add(ContactType.FRIEND, 11, "Bob"));
        assertEquals(ContactException.Reason.LIST_FULL, e.reason());
    }

    @Test
    void functionalAddAndRemoveShouldBePersisted() throws Exception {
        Account alice = dataSet.push(new Account(-1, "alice", "", "Alice"));

        GamePlayer player = gamePlayer(true);
        AccountContact expected = new AccountContact(player.account().id(), player.account().serverId(), alice.id(), ContactType.FRIEND);

        player.contacts().add(ContactType.FRIEND, alice.id(), "Alice");
        assertTrue(repository.has(expected));
        assertEquals(ContactType.FRIEND, repository.get(expected).type());

        player.contacts().remove(ContactType.FRIEND, "Alice");
        assertFalse(repository.has(expected));
    }

    @Test
    void loadNotifyOnConnectDefaultValue() {
        assertTrue(service.load(session, session.account()).notifyOnConnect());
    }

    @Test
    void loadNotifyOnConnectStoredValue() {
        GameAccount account = session.account();

        dataSet.push(new AccountContactSettings(account.id(), account.serverId(), false));
        dataSet.push(new AccountContactSettings(account.id(), account.serverId() + 1, true)); // Other server

        assertFalse(service.load(session, account).notifyOnConnect());
    }

    @Test
    void functionalSetNotifyOnConnectShouldBePersisted() throws Exception {
        GamePlayer player = gamePlayer(true);
        AccountContactSettingsRepository settingsRepository = container.get(AccountContactSettingsRepository.class);
        AccountContactSettings key = new AccountContactSettings(player.account().id(), player.account().serverId());

        player.contacts().setNotifyOnConnect(false);
        assertFalse(settingsRepository.get(key).notifyOnConnect());

        player.contacts().setNotifyOnConnect(true);
        assertTrue(settingsRepository.get(key).notifyOnConnect());
    }
}
