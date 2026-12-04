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

import fr.quatrevieux.araknemu.data.constant.ContactType;
import fr.quatrevieux.araknemu.data.living.entity.account.AccountContact;
import fr.quatrevieux.araknemu.game.account.contact.event.ContactAdded;
import fr.quatrevieux.araknemu.game.account.contact.event.ContactRemoved;
import fr.quatrevieux.araknemu.game.account.contact.event.NotifyOnConnectChanged;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ContactListTest {
    private List<Object> events;
    private ContactList list;

    @BeforeEach
    void setUp() {
        events = new ArrayList<>();
        list = new ContactList(events::add, 1, 2, 3, Arrays.asList(
            new ContactEntry(new AccountContact(1, 2, 10, ContactType.FRIEND), "Bob"),
            new ContactEntry(new AccountContact(1, 2, 11, ContactType.ENEMY), "Robert"),
            new ContactEntry(new AccountContact(1, 2, 12, ContactType.FRIEND), "Alice")
        ));
    }

    @Test
    void all() {
        assertEquals("Bob,Alice", pseudos(list.all(ContactType.FRIEND)));
        assertEquals("Robert", pseudos(list.all(ContactType.ENEMY)));
    }

    @Test
    void allEmpty() {
        list = new ContactList(events::add, 1, 2, 3, Collections.emptyList());

        assertTrue(list.all(ContactType.FRIEND).isEmpty());
        assertTrue(list.all(ContactType.ENEMY).isEmpty());
    }

    @Test
    void get() {
        assertEquals("Bob", list.get(10).get().pseudo());
        assertEquals(ContactType.ENEMY, list.get(11).get().type());
        assertFalse(list.get(404).isPresent());
    }

    @Test
    void find() {
        assertEquals(10, list.find(ContactType.FRIEND, "Bob").get().accountId());
        assertEquals(10, list.find(ContactType.FRIEND, "bOB").get().accountId());
        assertFalse(list.find(ContactType.ENEMY, "Bob").isPresent());
        assertFalse(list.find(ContactType.FRIEND, "Unknown").isPresent());
    }

    @Test
    void has() {
        assertTrue(list.has(ContactType.FRIEND, 10));
        assertFalse(list.has(ContactType.ENEMY, 10));
        assertTrue(list.has(ContactType.ENEMY, 11));
        assertFalse(list.has(ContactType.FRIEND, 404));
    }

    @Test
    void countAndIsFull() {
        assertEquals(2, list.count(ContactType.FRIEND));
        assertEquals(1, list.count(ContactType.ENEMY));
        assertFalse(list.isFull(ContactType.FRIEND));
        assertFalse(list.isFull(ContactType.ENEMY));
    }

    @Test
    void addSuccess() throws ContactException {
        ContactEntry entry = list.add(ContactType.FRIEND, 13, "John");

        assertEquals(13, entry.accountId());
        assertEquals("John", entry.pseudo());
        assertEquals(ContactType.FRIEND, entry.type());
        assertEquals(1, entry.entity().accountId());
        assertEquals(2, entry.entity().serverId());
        assertEquals(13, entry.entity().contactAccountId());

        assertTrue(list.has(ContactType.FRIEND, 13));
        assertEquals("Bob,Alice,John", pseudos(list.all(ContactType.FRIEND)));
        assertTrue(list.isFull(ContactType.FRIEND));

        assertEquals(1, events.size());
        assertInstanceOf(ContactAdded.class, events.get(0));
        assertSame(entry, ((ContactAdded) events.get(0)).entry());
    }

    @Test
    void addSelf() {
        assertReason(ContactException.Reason.SELF, () -> list.add(ContactType.FRIEND, 1, "Me"));
        assertTrue(events.isEmpty());
    }

    @Test
    void addAlreadyAddedSameType() {
        assertReason(ContactException.Reason.ALREADY_ADDED, () -> list.add(ContactType.FRIEND, 10, "Bob"));
        assertTrue(events.isEmpty());
    }

    @Test
    void addAlreadyAddedOtherType() {
        assertReason(ContactException.Reason.ALREADY_ADDED, () -> list.add(ContactType.ENEMY, 10, "Bob"));
        assertTrue(list.has(ContactType.FRIEND, 10));
        assertTrue(events.isEmpty());
    }

    @Test
    void addListFull() throws ContactException {
        list.add(ContactType.FRIEND, 13, "John");
        events.clear();

        assertReason(ContactException.Reason.LIST_FULL, () -> list.add(ContactType.FRIEND, 14, "Jane"));
        assertFalse(list.get(14).isPresent());
        assertTrue(events.isEmpty());
    }

    @Test
    void addEnemyWhenFriendListIsFull() throws ContactException {
        list.add(ContactType.FRIEND, 13, "John");

        list.add(ContactType.ENEMY, 14, "Jane");

        assertTrue(list.has(ContactType.ENEMY, 14));
    }

    @Test
    void removeSuccess() throws ContactException {
        ContactEntry entry = list.remove(ContactType.FRIEND, "bob");

        assertEquals(10, entry.accountId());
        assertFalse(list.get(10).isPresent());
        assertEquals("Alice", pseudos(list.all(ContactType.FRIEND)));

        assertEquals(1, events.size());
        assertInstanceOf(ContactRemoved.class, events.get(0));
        assertSame(entry, ((ContactRemoved) events.get(0)).entry());
    }

    @Test
    void removeNotFound() {
        assertReason(ContactException.Reason.NOT_FOUND, () -> list.remove(ContactType.FRIEND, "Unknown"));
        assertTrue(events.isEmpty());
    }

    @Test
    void removeWithWrongType() {
        assertReason(ContactException.Reason.NOT_FOUND, () -> list.remove(ContactType.ENEMY, "Bob"));
        assertTrue(list.has(ContactType.FRIEND, 10));
        assertTrue(events.isEmpty());
    }

    @Test
    void canAddAgainAfterRemove() throws ContactException {
        list.remove(ContactType.FRIEND, "Bob");
        list.add(ContactType.ENEMY, 10, "Bob");

        assertTrue(list.has(ContactType.ENEMY, 10));
    }

    @Test
    void notifyOnConnectEnabledByDefault() {
        assertTrue(list.notifyOnConnect());
        assertFalse(new ContactList(events::add, 1, 2, 3, Collections.emptyList(), false).notifyOnConnect());
    }

    @Test
    void setNotifyOnConnect() {
        events.clear();

        list.setNotifyOnConnect(false);

        assertFalse(list.notifyOnConnect());
        assertEquals(1, events.size());
        assertInstanceOf(NotifyOnConnectChanged.class, events.get(0));

        NotifyOnConnectChanged event = (NotifyOnConnectChanged) events.get(0);

        assertFalse(event.enabled());
        assertEquals(1, event.settings().accountId());
        assertEquals(2, event.settings().serverId());

        list.setNotifyOnConnect(true);

        assertTrue(list.notifyOnConnect());
        assertEquals(2, events.size());
        assertTrue(((NotifyOnConnectChanged) events.get(1)).enabled());
    }

    @Test
    void setNotifyOnConnectWithoutChangeShouldNotDispatchEvent() {
        events.clear();

        list.setNotifyOnConnect(true);

        assertTrue(list.notifyOnConnect());
        assertTrue(events.isEmpty());
    }

    private void assertReason(ContactException.Reason reason, ThrowingAction action) {
        ContactException e = assertThrows(ContactException.class, action::run);

        assertEquals(reason, e.reason());
    }

    private static String pseudos(List<ContactEntry> entries) {
        return entries.stream().map(ContactEntry::pseudo).collect(Collectors.joining(","));
    }

    @FunctionalInterface
    private interface ThrowingAction {
        void run() throws Exception;
    }
}
