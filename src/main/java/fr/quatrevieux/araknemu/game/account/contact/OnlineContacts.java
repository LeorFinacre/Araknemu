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

import fr.quatrevieux.araknemu.core.event.EventsSubscriber;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.data.constant.ContactType;
import fr.quatrevieux.araknemu.game.listener.player.contact.NotifyFriendsOnConnect;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.PlayerService;
import fr.quatrevieux.araknemu.game.player.event.PlayerLoaded;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Resolve the online state of contacts, find online players to add or remove from a contact list,
 * and notify friends when a player joins the game
 */
public final class OnlineContacts implements EventsSubscriber {
    private final PlayerService playerService;

    public OnlineContacts(PlayerService playerService) {
        this.playerService = playerService;
    }

    @Override
    public Listener[] listeners() {
        return new Listener[] {
            new Listener<PlayerLoaded>() {
                @Override
                public void on(PlayerLoaded event) {
                    event.player().dispatcher().add(new NotifyFriendsOnConnect(event.player(), OnlineContacts.this));
                }

                @Override
                public Class<PlayerLoaded> event() {
                    return PlayerLoaded.class;
                }
            },
        };
    }

    /**
     * Find an online player by its character name (case insensitive)
     *
     * @param name The character name
     *
     * @return The player, or an empty optional if not online
     */
    public Optional<GamePlayer> byName(String name) {
        try {
            return Optional.of(playerService.get(name));
        } catch (NoSuchElementException e) {
            return Optional.empty();
        }
    }

    /**
     * Find an online player by its account pseudo (case insensitive)
     *
     * @param pseudo The account pseudo
     *
     * @return The player, or an empty optional if no character of this account is online
     */
    public Optional<GamePlayer> byPseudo(String pseudo) {
        return playerService
            .filter(player -> pseudo.equalsIgnoreCase(player.account().pseudo()))
            .findFirst()
        ;
    }

    /**
     * Resolve the state of a contact entry for the given owner
     *
     * @param owner The owner of the contact list
     * @param entry The contact entry
     */
    public ContactStatus status(GamePlayer owner, ContactEntry entry) {
        final GamePlayer contact = playerService.findByAccount(entry.accountId()).orElse(null);

        if (contact == null) {
            return new ContactStatus(entry, null, false);
        }

        return new ContactStatus(
            entry,
            contact,
            contact.contacts().has(ContactType.FRIEND, owner.account().id())
        );
    }

    /**
     * Get online players who should be notified when the given player joins the game
     * i.e. players who have the player as friend, and with the notification enabled
     *
     * @param player The joining player
     */
    public Stream<GamePlayer> friendsToNotify(GamePlayer player) {
        final int accountId = player.account().id();

        return playerService.filter(other ->
            other != player
            && other.contacts().notifyOnConnect()
            && other.contacts().has(ContactType.FRIEND, accountId)
        );
    }

    /**
     * Resolve the state of all contacts of the given type
     *
     * @param owner The owner of the contact list
     * @param type The contact type
     */
    public List<ContactStatus> list(GamePlayer owner, ContactType type) {
        return owner.contacts().all(type).stream()
            .map(entry -> status(owner, entry))
            .collect(Collectors.toList())
        ;
    }
}
