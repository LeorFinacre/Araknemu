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

import fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException;
import fr.quatrevieux.araknemu.core.event.Dispatcher;
import fr.quatrevieux.araknemu.core.event.EventsSubscriber;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.data.living.entity.account.Account;
import fr.quatrevieux.araknemu.data.living.entity.account.AccountContact;
import fr.quatrevieux.araknemu.data.living.entity.account.AccountContactSettings;
import fr.quatrevieux.araknemu.data.living.repository.account.AccountContactRepository;
import fr.quatrevieux.araknemu.data.living.repository.account.AccountContactSettingsRepository;
import fr.quatrevieux.araknemu.data.living.repository.account.AccountRepository;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.account.GameAccount;
import fr.quatrevieux.araknemu.game.listener.player.contact.DeleteContact;
import fr.quatrevieux.araknemu.game.listener.player.contact.SaveContact;
import fr.quatrevieux.araknemu.game.listener.player.contact.SaveContactSettings;
import fr.quatrevieux.araknemu.game.listener.player.contact.SendNotifyOnConnectState;
import fr.quatrevieux.araknemu.game.player.event.PlayerLoaded;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service for handle account contacts (friends and enemies)
 */
public final class ContactService implements EventsSubscriber {
    private final AccountContactRepository repository;
    private final AccountContactSettingsRepository settingsRepository;
    private final AccountRepository accountRepository;
    private final GameConfiguration.PlayerConfiguration configuration;

    public ContactService(AccountContactRepository repository, AccountContactSettingsRepository settingsRepository, AccountRepository accountRepository, GameConfiguration.PlayerConfiguration configuration) {
        this.repository = repository;
        this.settingsRepository = settingsRepository;
        this.accountRepository = accountRepository;
        this.configuration = configuration;
    }

    @Override
    public Listener[] listeners() {
        return new Listener[] {
            new Listener<PlayerLoaded>() {
                @Override
                public void on(PlayerLoaded event) {
                    event.player().dispatcher().add(new SaveContact(repository));
                    event.player().dispatcher().add(new DeleteContact(repository));
                    event.player().dispatcher().add(new SaveContactSettings(settingsRepository));
                    event.player().dispatcher().add(new SendNotifyOnConnectState(event.player()));
                }

                @Override
                public Class<PlayerLoaded> event() {
                    return PlayerLoaded.class;
                }
            },
        };
    }

    /**
     * Load the contact list of the account, for the current server
     *
     * Contacts whose account no longer exists are ignored
     *
     * @param dispatcher Dispatcher used by the contact list to notify changes
     * @param account The owner account
     */
    public ContactList load(Dispatcher dispatcher, GameAccount account) {
        final Collection<AccountContact> contacts = repository.byAccount(account.id(), account.serverId());
        final List<ContactEntry> entries = new ArrayList<>(contacts.size());

        if (!contacts.isEmpty()) {
            final Map<Integer, String> pseudos = loadPseudos(contacts);

            for (AccountContact contact : contacts) {
                final String pseudo = pseudos.get(contact.contactAccountId());

                if (pseudo != null) {
                    entries.add(new ContactEntry(contact, pseudo));
                }
            }
        }

        return new ContactList(dispatcher, account.id(), account.serverId(), configuration.maxContacts(), entries, loadNotifyOnConnect(account));
    }

    /**
     * Load the friend connection notification setting
     * The notification is enabled by default
     */
    private boolean loadNotifyOnConnect(GameAccount account) {
        try {
            return settingsRepository.get(new AccountContactSettings(account.id(), account.serverId())).notifyOnConnect();
        } catch (EntityNotFoundException e) {
            return true;
        }
    }

    /**
     * Load the pseudo of each contact account, indexed by the account id
     */
    private Map<Integer, String> loadPseudos(Collection<AccountContact> contacts) {
        final Map<Integer, String> pseudos = new HashMap<>();
        final int[] ids = contacts.stream().mapToInt(AccountContact::contactAccountId).toArray();

        for (Account contactAccount : accountRepository.findByIds(ids)) {
            pseudos.put(contactAccount.id(), contactAccount.pseudo());
        }

        return pseudos;
    }
}
