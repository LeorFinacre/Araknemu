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

import fr.quatrevieux.araknemu.core.event.Dispatcher;
import fr.quatrevieux.araknemu.data.constant.ContactType;
import fr.quatrevieux.araknemu.data.living.entity.account.AccountContact;
import fr.quatrevieux.araknemu.data.living.entity.account.AccountContactSettings;
import fr.quatrevieux.araknemu.game.account.contact.event.ContactAdded;
import fr.quatrevieux.araknemu.game.account.contact.event.ContactRemoved;
import fr.quatrevieux.araknemu.game.account.contact.event.NotifyOnConnectChanged;
import org.checkerframework.checker.index.qual.NonNegative;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Contact list (friends and enemies) of an account, on the current game server
 *
 * An account can be either a friend or an enemy, but not both at the same time.
 * Each list (friends and enemies) is limited to the same maximum size.
 *
 * Changes are only performed in memory: {@link ContactAdded} and {@link ContactRemoved} events
 * are dispatched so that listeners can persist them and notify the client.
 */
public final class ContactList implements Dispatcher {
    private final Dispatcher dispatcher;
    private final int accountId;
    private final int serverId;
    private final @NonNegative int maxSize;
    private boolean notifyOnConnect;

    /**
     * Entries indexed by the contact account id, in insertion order
     */
    private final Map<Integer, ContactEntry> entries = new LinkedHashMap<>();

    /**
     * @param dispatcher Dispatcher used to notify changes
     * @param accountId The owner account id
     * @param serverId The current game server id
     * @param maxSize Maximum number of contacts per type
     * @param entries Already stored entries
     * @param notifyOnConnect Does the owner should be notified when a friend connects ?
     */
    public ContactList(Dispatcher dispatcher, int accountId, int serverId, @NonNegative int maxSize, Collection<ContactEntry> entries, boolean notifyOnConnect) {
        this.dispatcher = dispatcher;
        this.accountId = accountId;
        this.serverId = serverId;
        this.maxSize = maxSize;
        this.notifyOnConnect = notifyOnConnect;

        for (ContactEntry entry : entries) {
            this.entries.put(entry.accountId(), entry);
        }
    }

    /**
     * Create the contact list with friend connection notification enabled
     *
     * @param dispatcher Dispatcher used to notify changes
     * @param accountId The owner account id
     * @param serverId The current game server id
     * @param maxSize Maximum number of contacts per type
     * @param entries Already stored entries
     */
    public ContactList(Dispatcher dispatcher, int accountId, int serverId, @NonNegative int maxSize, Collection<ContactEntry> entries) {
        this(dispatcher, accountId, serverId, maxSize, entries, true);
    }

    /**
     * Does the owner should be notified when one of its friends connects ?
     */
    public boolean notifyOnConnect() {
        return notifyOnConnect;
    }

    /**
     * Enable or disable the friend connection notification
     * The {@link NotifyOnConnectChanged} event is dispatched only if the value has changed
     *
     * @param notifyOnConnect true to enable the notification
     */
    public void setNotifyOnConnect(boolean notifyOnConnect) {
        if (this.notifyOnConnect == notifyOnConnect) {
            return;
        }

        this.notifyOnConnect = notifyOnConnect;
        dispatch(new NotifyOnConnectChanged(new AccountContactSettings(accountId, serverId, notifyOnConnect)));
    }

    @Override
    public void dispatch(Object event) {
        dispatcher.dispatch(event);
    }

    /**
     * Get all contacts of the given type, in insertion order
     */
    public List<ContactEntry> all(ContactType type) {
        return entries.values().stream()
            .filter(entry -> entry.type() == type)
            .collect(Collectors.toList())
        ;
    }

    /**
     * Get the contact entry of the given account, regardless of its type
     *
     * @param contactAccountId The contact account id
     */
    public Optional<ContactEntry> get(int contactAccountId) {
        return Optional.ofNullable(entries.get(contactAccountId));
    }

    /**
     * Find a contact by its account pseudo (case insensitive)
     *
     * @param type The contact type
     * @param pseudo The contact account pseudo
     */
    public Optional<ContactEntry> find(ContactType type, String pseudo) {
        return entries.values().stream()
            .filter(entry -> entry.type() == type && entry.pseudo().equalsIgnoreCase(pseudo))
            .findFirst()
        ;
    }

    /**
     * Check if the account is present on the list with the given type
     *
     * @param type The contact type
     * @param contactAccountId The contact account id
     */
    public boolean has(ContactType type, int contactAccountId) {
        return get(contactAccountId).filter(entry -> entry.type() == type).isPresent();
    }

    /**
     * Count the number of contacts of the given type
     */
    @SuppressWarnings("return") // A stream count is always non-negative, but cannot be inferred
    public @NonNegative int count(ContactType type) {
        return (int) entries.values().stream()
            .filter(entry -> entry.type() == type)
            .count()
        ;
    }

    /**
     * Check if the list of the given type has reached the maximum size
     */
    public boolean isFull(ContactType type) {
        return count(type) >= maxSize;
    }

    /**
     * Add a new contact
     *
     * @param type The contact type
     * @param contactAccountId The contact account id
     * @param pseudo The contact account pseudo
     *
     * @return The created entry
     *
     * @throws ContactException When the contact cannot be added (self, already added, or list full)
     */
    public ContactEntry add(ContactType type, int contactAccountId, String pseudo) throws ContactException {
        if (contactAccountId == accountId) {
            throw new ContactException(ContactException.Reason.SELF);
        }

        if (entries.containsKey(contactAccountId)) {
            throw new ContactException(ContactException.Reason.ALREADY_ADDED);
        }

        if (isFull(type)) {
            throw new ContactException(ContactException.Reason.LIST_FULL);
        }

        final ContactEntry entry = new ContactEntry(
            new AccountContact(accountId, serverId, contactAccountId, type),
            pseudo
        );

        entries.put(contactAccountId, entry);
        dispatch(new ContactAdded(entry));

        return entry;
    }

    /**
     * Remove a contact by its account pseudo
     *
     * @param type The contact type
     * @param pseudo The contact account pseudo (case insensitive)
     *
     * @return The removed entry
     *
     * @throws ContactException When the contact is not found on the list of the given type
     */
    public ContactEntry remove(ContactType type, String pseudo) throws ContactException {
        final ContactEntry entry = find(type, pseudo)
            .orElseThrow(() -> new ContactException(ContactException.Reason.NOT_FOUND))
        ;

        entries.remove(entry.accountId());
        dispatch(new ContactRemoved(entry));

        return entry;
    }
}
