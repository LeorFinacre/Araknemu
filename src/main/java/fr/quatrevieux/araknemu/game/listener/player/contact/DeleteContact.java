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

package fr.quatrevieux.araknemu.game.listener.player.contact;

import fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.data.living.repository.account.AccountContactRepository;
import fr.quatrevieux.araknemu.game.account.contact.event.ContactRemoved;

/**
 * Delete the removed contact from the database
 */
public final class DeleteContact implements Listener<ContactRemoved> {
    private final AccountContactRepository repository;

    public DeleteContact(AccountContactRepository repository) {
        this.repository = repository;
    }

    @Override
    public void on(ContactRemoved event) {
        try {
            repository.delete(event.entry().entity());
        } catch (EntityNotFoundException e) {
            // The contact is already deleted (e.g. removed from another session): nothing to do
        }
    }

    @Override
    public Class<ContactRemoved> event() {
        return ContactRemoved.class;
    }
}
