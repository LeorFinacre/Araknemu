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
 * Copyright (c) 2017-2019 Vincent Quatrevieux
 */

package fr.quatrevieux.araknemu.realm.host;

import fr.quatrevieux.araknemu.core.event.Dispatcher;
import fr.quatrevieux.araknemu.data.living.repository.player.PlayerRepository;
import fr.quatrevieux.araknemu.data.value.ServerCharacters;
import fr.quatrevieux.araknemu.realm.authentication.AuthenticationAccount;
import fr.quatrevieux.araknemu.realm.host.event.HostsUpdated;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Handle game server hosts
 */
public final class HostService {
    private final PlayerRepository playerRepository;
    private final Dispatcher dispatcher;

    private final ConcurrentMap<Integer, GameHost> hosts = new ConcurrentHashMap<>();

    public HostService(PlayerRepository playerRepository, Dispatcher dispatcher) {
        this.playerRepository = playerRepository;
        this.dispatcher = dispatcher;
    }

    /**
     * Get all declared hosts
     */
    public Collection<GameHost> all() {
        return hosts.values();
    }

    /**
     * Declare an host
     */
    public void declare(GameHost host) {
        hosts.put(host.id(), host);
        dispatcher.dispatch(new HostsUpdated(hosts.values()));
    }

    /**
     * Update the host status
     *
     * @param id Host race
     * @param state Host state
     * @param canLog Can log into server
     */
    public void updateHost(int id, GameHost.State state, boolean canLog) {
        final GameHost host = hosts.get(id);

        if (host == null) {
            throw new NoSuchElementException("Host " + id + " is not found");
        }

        host.setState(state);
        host.setCanLog(canLog);
        dispatcher.dispatch(new HostsUpdated(hosts.values()));
    }

    /**
     * Check if the requested host is available for login
     * @param id The host race
     */
    public boolean isAvailable(int id) {
        final GameHost host = hosts.get(id);

        return host != null && host.canLog();
    }

    /**
     * Get a game host
     * @param id The host race
     */
    public GameHost get(int id) {
        final GameHost host = hosts.get(id);

        if (host == null) {
            throw new NoSuchElementException("Host " + id + " is not found");
        }

        return host;
    }

    /**
     * Find a game host
     *
     * @param id The host id
     *
     * @return The host, or null if not declared
     */
    public @Nullable GameHost find(int id) {
        return hosts.get(id);
    }

    /**
     * Check if the account is logged into one of the game servers
     *
     * All the game servers are requested at the same time, and the response is sent once all of them have responded
     *
     * @param account Account to check
     * @param response The response callback
     */
    public void checkLogin(AuthenticationAccount account, GameConnector.HostResponse<Boolean> response) {
        final Collection<GameHost> requested = new ArrayList<>(all());

        if (requested.isEmpty()) {
            response.response(false);
            return;
        }

        final AtomicInteger remaining = new AtomicInteger(requested.size());
        final AtomicBoolean logged = new AtomicBoolean(false);

        for (GameHost host : requested) {
            host.connector().checkLogin(account, r -> {
                if (r) {
                    logged.set(true);
                }

                if (remaining.decrementAndGet() == 0) {
                    response.response(logged.get());
                }
            });
        }
    }

    /**
     * Get characters count for each hosts
     */
    public Collection<ServerCharacters> charactersByHost(AuthenticationAccount account) {
        return playerRepository.accountCharactersCount(
            account.id()
        );
    }

    /**
     * Search for the friend servers
     *
     * @param pseudo The friend account pseudo
     */
    public Collection<ServerCharacters> searchFriendServers(String pseudo) {
        return playerRepository.serverCharactersCountByAccountPseudo(pseudo);
    }
}
