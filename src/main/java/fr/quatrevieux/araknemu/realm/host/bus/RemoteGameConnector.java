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

package fr.quatrevieux.araknemu.realm.host.bus;

import fr.quatrevieux.araknemu.core.network.bus.BusLink;
import fr.quatrevieux.araknemu.core.network.bus.BusProtocol;
import fr.quatrevieux.araknemu.realm.authentication.AuthenticationAccount;
import fr.quatrevieux.araknemu.realm.host.GameConnector;
import org.apache.logging.log4j.Logger;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

/**
 * Connector to a game server running in another process, through the bus
 *
 * Each request waits for the response of the game server until the timeout :
 * without response, or when the connection is lost, the account is considered as not logged,
 * and no token is returned (i.e. an empty token)
 */
public final class RemoteGameConnector implements GameConnector {
    private final int serverId;
    private final BusLink link;
    private final ScheduledExecutorService scheduler;
    private final Duration timeout;
    private final Logger logger;

    private final AtomicInteger lastRequestId = new AtomicInteger();
    private final Map<Integer, Consumer<String>> pending = new ConcurrentHashMap<>();

    public RemoteGameConnector(int serverId, BusLink link, ScheduledExecutorService scheduler, Duration timeout, Logger logger) {
        this.serverId = serverId;
        this.link = link;
        this.scheduler = scheduler;
        this.timeout = timeout;
        this.logger = logger;
    }

    @Override
    public void checkLogin(AuthenticationAccount account, HostResponse<Boolean> response) {
        request(BusProtocol.LOGIN, account, value -> response.response("1".equals(value)), "0");
    }

    @Override
    public void token(AuthenticationAccount account, HostResponse<String> response) {
        request(BusProtocol.TOKEN, account, response::response, "");
    }

    /**
     * Check if the game server is still connected
     */
    public boolean connected() {
        return link.isOpen();
    }

    /**
     * Handle a response of the game server
     *
     * @param requestId The request id
     * @param value The response value
     */
    public void response(int requestId, String value) {
        final Consumer<String> callback = pending.remove(requestId);

        if (callback != null) {
            callback.accept(value);
        }
    }

    /**
     * The connection is lost : all the pending requests are failed
     */
    public void disconnected() {
        for (Integer requestId : new ArrayList<>(pending.keySet())) {
            fail(requestId);
        }
    }

    private void request(String type, AuthenticationAccount account, Consumer<String> callback, String failure) {
        if (!link.isOpen()) {
            callback.accept(failure);
            return;
        }

        final int requestId = lastRequestId.incrementAndGet();

        pending.put(requestId, value -> callback.accept(value.isEmpty() ? failure : value));
        scheduler.schedule(() -> timeout(requestId), timeout.toMillis(), TimeUnit.MILLISECONDS);

        link.send(type + " " + requestId + " " + account.id());
    }

    private void timeout(int requestId) {
        if (pending.containsKey(requestId)) {
            logger.warn("Game server {} has not responded to the request {} in {}", serverId, requestId, timeout);
            fail(requestId);
        }
    }

    private void fail(int requestId) {
        response(requestId, "");
    }
}
